"""
Flask API for DDI Predictor
Uses ddi_full.csv with 161,770 interactions
Models: GNN (87.26%) + Attention-DNN (82.65%)
"""

from flask import Flask, request, jsonify
import numpy as np
import tensorflow as tf
import keras
import pandas as pd
import os
import warnings
warnings.filterwarnings('ignore')

app = Flask(__name__)
BASE = os.path.dirname(os.path.abspath(__file__))
DATA = os.path.join(BASE, 'data')

# ─────────────────────────────────────────────
# Load ddi_full.csv
# ─────────────────────────────────────────────
print("=" * 50)
print("Loading ddi_full.csv...")
df          = None
lookup      = {}
DATA_LOADED = False

LABEL_MAP = {
    0:          'cause',
    1:          'decrease',
    2:          'increase',
    '0':        'cause',
    '1':        'decrease',
    '2':        'increase',
    'cause':    'cause',
    'decrease': 'decrease',
    'increase': 'increase'
}

try:
    csv_path = os.path.join(DATA, 'ddi_full.csv')
    df = pd.read_csv(csv_path)
    print(f"Loaded {len(df)} rows")
    print(f"Columns: {list(df.columns)}")
    print(f"Raw labels: {df['label'].unique().tolist()}")

    for _, row in df.iterrows():
        a = str(row['drugA']).strip().lower()
        b = str(row['drugB']).strip().lower()

        raw_label = row['label']
        label     = LABEL_MAP.get(raw_label, str(raw_label).lower())
        mech      = int(row['mech_code']) if 'mech_code' in df.columns else 45

        entry = {
            'label':     label,
            'mech_code': mech,
            'mechanism': str(row.get('mechanism', ''))
        }
        lookup[(a, b)] = entry
        lookup[(b, a)] = entry

    print(f"Labels mapped: {set(e['label'] for e in lookup.values())}")
    print(f"Unique pairs:  {len(lookup) // 2}")
    DATA_LOADED = True
    print("CSV loaded successfully")

except Exception as e:
    print(f"CSV load error: {e}")
    DATA_LOADED = False

# ─────────────────────────────────────────────
# Load ML Models
# ─────────────────────────────────────────────
print("\nLoading ML models...")
attn_model    = None
gnn_model     = None
MODELS_LOADED = False
classes       = np.array(['cause', 'decrease', 'increase'])

try:
    keras.config.enable_unsafe_deserialization()

    attn_model = tf.keras.models.load_model(
        os.path.join(BASE, 'models', 'attention_dnn_model.h5'))
    print("Attention-DNN loaded")

    gnn_model = tf.keras.models.load_model(
        os.path.join(BASE, 'models', 'gnn_model.keras'))
    print("GNN loaded")

    classes = np.load(
        os.path.join(DATA, 'label_classes.npy'),
        allow_pickle=True)
    print(f"Classes: {list(classes)}")

    MODELS_LOADED = True
    print("All models loaded")

except Exception as e:
    print(f"Model load error: {e}")
    MODELS_LOADED = False

# ─────────────────────────────────────────────
# Helper Functions
# ─────────────────────────────────────────────
def name_to_vector(name, length=64):
    vec = np.zeros(length)
    for i, c in enumerate(str(name).lower()[:length]):
        vec[i] = ord(c) / 128.0
    return vec


def run_ml_model(drugA, drugB, mech_code=45, use_gnn=True):
    if not MODELS_LOADED:
        return None, None
    try:
        x1    = name_to_vector(drugA)
        x2    = name_to_vector(drugB)
        mech  = np.array([mech_code / 91.0])
        X     = np.concatenate([x1, x2, mech]).reshape(1, -1)
        model = gnn_model if use_gnn else attn_model
        prob  = model.predict(X, verbose=0)[0]
        pred  = np.argmax(prob)
        label = str(classes[pred])
        return label, prob.tolist()
    except Exception as e:
        print(f"Model error: {e}")
        return None, None


def map_severity(label):
    mapping = {
        'cause':    'HIGH',
        'increase': 'HIGH',
        'decrease': 'MODERATE'
    }
    return mapping.get(str(label).lower(), 'LOW')


def get_description(label, drugA, drugB, mechanism=''):
    """
    IMPORTANT: No em dash or special characters here.
    Plain ASCII text only so Java parser works correctly.
    """
    label = str(label).lower().strip()

    if label == 'cause':
        base = (f"{drugA} + {drugB} CAUSES a new adverse effect. "
                f"This combination should be avoided.")
    elif label == 'increase':
        base = (f"{drugA} + {drugB} INCREASES drug effect. "
                f"Risk of toxicity. Monitor patient closely.")
    elif label == 'decrease':
        base = (f"{drugA} + {drugB} DECREASES drug effectiveness. "
                f"Consider dosage adjustment.")
    else:
        base = f"Interaction detected between {drugA} and {drugB}."

    mech_str = str(mechanism).strip()
    if mech_str and mech_str != 'nan' and mech_str != '':
        base += f" Mechanism: {mech_str}"

    return base


def get_color(severity):
    colors = {
        'HIGH':     '#c0392b',
        'MODERATE': '#e67e22',
        'LOW':      '#27ae60'
    }
    return colors.get(severity, '#7f8c8d')


# ─────────────────────────────────────────────
# Flask Routes
# ─────────────────────────────────────────────

@app.route('/predict', methods=['POST'])
def predict():
    try:
        data    = request.get_json()
        drug1   = str(data.get('drug1', '')).strip()
        drug2   = str(data.get('drug2', '')).strip()
        mech    = int(data.get('mechanism', 45))
        use_gnn = data.get('model', 'GNN') == 'GNN'

        if not drug1 or not drug2:
            return jsonify({"error": "Both drugs required"}), 400

        print(f"\n-> Predicting: {drug1} + {drug2}")

        result = {"drug1": drug1, "drug2": drug2}

        # ─────────────────────────────────────
        # TIER 1 — Exact Database Lookup
        # severity is ALWAYS first in the dict
        # NO em dash anywhere in any value
        # ─────────────────────────────────────
        key = (drug1.lower(), drug2.lower())
        if key in lookup:
            entry     = lookup[key]
            label     = entry['label']
            mechanism = entry.get('mechanism', '')
            mech_code = entry.get('mech_code', 45)
            severity  = map_severity(label)
            desc      = get_description(
                label, drug1, drug2, mechanism)

            result.update({
                "severity":       severity,
                "label":          label,
                "confidence":     "HIGH",
                "confidence_pct": 100,
                "source":         "database",
                "color":          get_color(severity),
                "formula1":       "N/A",
                "formula2":       "N/A",
                "mol_weight1":    "N/A",
                "mol_weight2":    "N/A",
                "description":    desc,
                "method":         "DrugBank Database Exact Match"
            })

            print(f"Tier 1 match: {label} -> {severity}")
            return jsonify(result)

        # ─────────────────────────────────────
        # TIER 2 — ML Model Prediction
        # severity is ALWAYS first in the dict
        # ─────────────────────────────────────
        if MODELS_LOADED:
            label, probs = run_ml_model(
                drug1, drug2, mech, use_gnn)

            if label is not None:
                severity   = map_severity(label)
                conf_pct   = int(max(probs) * 100)
                conf_lbl   = (
                    "HIGH"   if conf_pct >= 70 else
                    "MEDIUM" if conf_pct >= 50 else
                    "LOW"
                )
                model_name = (
                    "GNN 87.26 percent accuracy"
                    if use_gnn else
                    "Attention-DNN 82.65 percent accuracy"
                )
                prob_dict = {
                    str(classes[i]): round(p * 100, 1)
                    for i, p in enumerate(probs)
                }

                result.update({
                    "severity":       severity,
                    "label":          label,
                    "confidence":     conf_lbl,
                    "confidence_pct": conf_pct,
                    "source":         "ml_model",
                    "color":          get_color(severity),
                    "formula1":       "N/A",
                    "formula2":       "N/A",
                    "mol_weight1":    "N/A",
                    "mol_weight2":    "N/A",
                    "description":    get_description(
                                        label, drug1, drug2),
                    "method":         model_name,
                    "probabilities":  prob_dict
                })

                print(f"Tier 2 ML: {label} -> {severity} ({conf_pct}%)")
                return jsonify(result)

        # ─────────────────────────────────────
        # TIER 3 — Fallback
        # ─────────────────────────────────────
        result.update({
            "severity":       "LOW",
            "label":          "unknown",
            "confidence":     "LOW",
            "confidence_pct": 0,
            "source":         "fallback",
            "color":          "#7f8c8d",
            "formula1":       "N/A",
            "formula2":       "N/A",
            "mol_weight1":    "N/A",
            "mol_weight2":    "N/A",
            "description":    (
                f"No interaction data found for "
                f"{drug1} + {drug2}. "
                f"Consult a pharmacist."
            ),
            "method":         "No data found"
        })

        print("Tier 3: No data found")
        return jsonify(result)

    except Exception as e:
        print(f"Prediction error: {e}")
        return jsonify({
            "error":    str(e),
            "severity": "UNKNOWN"
        }), 500


@app.route('/health', methods=['GET'])
def health():
    return jsonify({
        "status":        "ok",
        "data_loaded":   DATA_LOADED,
        "models_loaded": MODELS_LOADED,
        "total_pairs":   len(lookup) // 2,
        "gnn":           gnn_model is not None,
        "dnn":           attn_model is not None,
        "classes":       list(classes),
        "accuracy": {
            "gnn":           "87.26%",
            "attention_dnn": "82.65%"
        }
    })


@app.route('/stats', methods=['GET'])
def stats():
    if df is None:
        return jsonify({"error": "Data not loaded"})

    label_counts = {}
    for k, v in df['label'].value_counts().items():
        display = LABEL_MAP.get(k, str(k))
        label_counts[display] = int(v)

    return jsonify({
        "total_interactions": len(df),
        "unique_pairs":       len(lookup) // 2,
        "label_distribution": label_counts,
        "columns":            list(df.columns),
        "models": {
            "gnn":           "87.26% accuracy",
            "attention_dnn": "82.65% accuracy"
        }
    })


@app.route('/search', methods=['GET'])
def search():
    q = request.args.get('q', '').strip().lower()
    if len(q) < 2:
        return jsonify([])

    matches = set()
    for (a, b) in lookup.keys():
        if q in a:
            matches.add(a.title())
        if q in b:
            matches.add(b.title())

    return jsonify(sorted(list(matches))[:15])


@app.route('/test', methods=['GET'])
def test():
    drug1 = request.args.get('drug1', 'Aspirin')
    drug2 = request.args.get('drug2', 'Warfarin')
    key   = (drug1.lower(), drug2.lower())

    if key in lookup:
        entry = lookup[key]
        return jsonify({
            "found":     True,
            "drug1":     drug1,
            "drug2":     drug2,
            "label":     entry['label'],
            "severity":  map_severity(entry['label']),
            "mech_code": entry['mech_code']
        })
    else:
        return jsonify({
            "found":   False,
            "drug1":   drug1,
            "drug2":   drug2,
            "message": "Not in database - will use ML model"
        })


if __name__ == '__main__':
    print("\n" + "=" * 50)
    print("DDI Flask API")
    print("URL: http://localhost:5000")
    print(f"Pairs:  {len(lookup) // 2}")
    print(f"GNN:    {'YES' if gnn_model  else 'NO'}")
    print(f"DNN:    {'YES' if attn_model else 'NO'}")
    print("=" * 50 + "\n")
    app.run(host='0.0.0.0', port=5000, debug=False)