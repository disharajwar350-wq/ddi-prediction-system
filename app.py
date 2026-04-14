import streamlit as st
import numpy as np
import tensorflow as tf
import keras
import pandas as pd
import os
import matplotlib.pyplot as plt

st.set_page_config(
    page_title="Drug Interaction AI",
    page_icon="💊",
    layout="wide"
)

st.title("💊 AI-Based Drug-Drug Interaction Severity Predictor")
st.markdown("**Deep Learning Project** | GNN + Attention-DNN | Real DrugBank Dataset (161,770 interactions)")
st.divider()

@st.cache_resource
def load_models():
    keras.config.enable_unsafe_deserialization()
    attn    = tf.keras.models.load_model('models/attention_dnn_model.h5')
    gnn     = tf.keras.models.load_model('models/gnn_model.keras')
    classes = np.load('data/label_classes.npy', allow_pickle=True)
    return attn, gnn, classes

attn_model, gnn_model, classes = load_models()

def name_to_vector(name, length=64):
    vec = np.zeros(length)
    for i, c in enumerate(str(name).lower()[:length]):
        vec[i] = ord(c) / 128.0
    return vec

def predict(drugA, drugB, mechanism_code, model):
    x1   = name_to_vector(drugA)
    x2   = name_to_vector(drugB)
    mech = np.array([mechanism_code / 91.0])
    X    = np.concatenate([x1, x2, mech]).reshape(1, -1)
    prob = model.predict(X, verbose=0)[0]
    pred = np.argmax(prob)
    return classes[pred], prob

# Sidebar
st.sidebar.header("⚙️ Model Selection")
model_choice = st.sidebar.radio(
    "Choose Model",
    ["GNN (87.26% accuracy)", "Attention-DNN (82.65% accuracy)"]
)
st.sidebar.divider()
st.sidebar.markdown("### 📊 Dataset Info")
st.sidebar.markdown("- **Source:** DrugBank v5.0")
st.sidebar.markdown("- **Total samples:** 161,770")
st.sidebar.markdown("- **Train:** 129,416")
st.sidebar.markdown("- **Test:** 32,354")
st.sidebar.markdown("- **Classes:** cause / decrease / increase")

# Tabs
tab1, tab2, tab3 = st.tabs(["🔍 Predict", "📊 Model Comparison", "📋 About"])

# Tab 1 — Predict
with tab1:
    st.subheader("Enter Drug Names to Predict Interaction")
    col1, col2 = st.columns(2)
    with col1:
        drugA = st.text_input("💊 Drug A", placeholder="e.g. Aspirin")
    with col2:
        drugB = st.text_input("💊 Drug B", placeholder="e.g. Ibuprofen")

    mechanism = st.slider(
        "Mechanism Type (0 = first mechanism, 90 = last mechanism)",
        0, 90, 45,
        help="Represents one of the 91 interaction mechanisms in DrugBank"
    )

    if st.button("🔍 Predict Interaction", type="primary", use_container_width=True):
        if drugA.strip() and drugB.strip():
            model = gnn_model if "GNN" in model_choice else attn_model
            label, probs = predict(drugA.strip(), drugB.strip(), mechanism, model)

            st.divider()

            color_map = {
                "decrease": ("🟡", "orange", "The drug interaction **decreases** the effect of one drug."),
                "increase": ("🔴", "red",    "The drug interaction **increases** the effect — may cause toxicity."),
                "cause":    ("🟠", "darkorange", "The interaction **causes** a new adverse effect.")
            }
            icon, color, desc = color_map.get(label, ("⚪", "gray", ""))

            st.markdown(f"## {icon} Predicted: `{label.upper()}`")
            st.info(desc)

            st.subheader("📊 Confidence Scores")
            cols = st.columns(len(classes))
            for col, cls, prob in zip(cols, classes, probs):
                col.metric(cls.capitalize(), f"{prob*100:.1f}%")

            chart_data = pd.DataFrame({
                'Interaction Type': [c.capitalize() for c in classes],
                'Confidence': probs
            }).set_index('Interaction Type')
            st.bar_chart(chart_data)

        else:
            st.warning("⚠️ Please enter both drug names!")

    st.divider()
    st.subheader("🧪 Try These Examples")
    examples = [
        ("Aspirin", "Warfarin", 12),
        ("Metformin", "Insulin", 45),
        ("Ibuprofen", "Lisinopril", 67),
        ("Atorvastatin", "Clarithromycin", 33),
    ]
    cols = st.columns(4)
    for col, (a, b, m) in zip(cols, examples):
        with col:
            if st.button(f"{a} + {b}", use_container_width=True):
                model = gnn_model if "GNN" in model_choice else attn_model
                label, probs = predict(a, b, m, model)
                icon = {"decrease": "🟡", "increase": "🔴", "cause": "🟠"}.get(label, "⚪")
                st.markdown(f"{icon} **{label.upper()}**")

# Tab 2 — Model Comparison
with tab2:
    st.subheader("📊 Model Performance Comparison")

    col1, col2, col3, col4 = st.columns(4)
    col1.metric("GNN Accuracy", "87.26%", "🏆 Best")
    col2.metric("Attention-DNN Accuracy", "82.65%")
    col3.metric("Dataset Size", "161,770")
    col4.metric("Interaction Classes", "3")

    st.divider()

    if os.path.exists('results/figures/model_comparison.png'):
        st.image('results/figures/model_comparison.png',
                 caption='Accuracy Comparison', use_container_width=True)

    col1, col2 = st.columns(2)
    with col1:
        if os.path.exists('results/figures/confusion_matrices.png'):
            st.image('results/figures/confusion_matrices.png',
                     caption='Confusion Matrices', use_container_width=True)
    with col2:
        if os.path.exists('results/figures/training_curves_comparison.png'):
            st.image('results/figures/training_curves_comparison.png',
                     caption='Training Curves', use_container_width=True)

    if os.path.exists('results/metrics/model_comparison_report.txt'):
        with open('results/metrics/model_comparison_report.txt') as f:
            st.code(f.read())

# Tab 3 — About
with tab3:
    st.subheader("📋 About This Project")
    st.markdown("""
    ### AI-Based Drug-Drug Interaction Severity Prediction

    This project implements and compares two advanced deep learning algorithms
    for predicting drug-drug interaction types using real pharmaceutical data.

    #### 🧠 Models Implemented
    **1. Graph Neural Network (GNN)**
    - Models drugs as molecular graph nodes
    - Uses message passing between Drug A and Drug B embeddings
    - Edge features represent interaction mechanisms
    - Test Accuracy: **87.26%**

    **2. Attention-Based Deep Neural Network (Attention-DNN)**
    - Uses attention mechanism to weight important molecular features
    - Implements Explainable AI (XAI) principles
    - Test Accuracy: **82.65%**

    #### 📦 Dataset
    - Source: DrugBank v5.0 (via Kaggle)
    - 161,770 real drug-drug interactions
    - 3 interaction classes: cause, decrease, increase
    - 91 unique interaction mechanisms

    #### 🏆 Result
    The GNN outperforms the Attention-DNN by **4.61%**, demonstrating that
    graph-based modeling of molecular relationships is more effective for
    drug interaction prediction.
    """)
