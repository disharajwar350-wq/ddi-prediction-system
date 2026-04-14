import pandas as pd

print("Reading ddi_full.csv...")
df = pd.read_csv(
    r'C:\Users\HP\Desktop\Medicine_AI_Project\data\ddi_full.csv'
)
print(f"Loaded {len(df)} rows")
print(f"Label values: {df['label'].unique()}")
print(f"Label dtype: {df['label'].dtype}")

# ── 1. Generate drug_info.csv ──────────────────────────────────
drugs_a = df[['drugA']].rename(columns={'drugA': 'name'})
drugs_b = df[['drugB']].rename(columns={'drugB': 'name'})
all_drugs = pd.concat([drugs_a, drugs_b]) \
              .drop_duplicates() \
              .reset_index(drop=True)
all_drugs['smiles'] = ''

output_drug_info = r'C:\Users\HP\Desktop\Medicine_AI_Project\drug_info.csv'
all_drugs.to_csv(output_drug_info, index=False)
print(f"\ndrug_info.csv saved -> {len(all_drugs)} unique drugs")

# ── 2. Generate drug_interactions.csv ─────────────────────────
# label column is already numeric: 0=cause, 1=decrease, 2=increase
# DataLoader.java expects: drugA, drugB, severity_code
out = df[['drugA', 'drugB', 'label']].copy()
out.columns = ['drugA', 'drugB', 'severity_code']

output_interactions = r'C:\Users\HP\Desktop\Medicine_AI_Project\drug_interactions.csv'
out.to_csv(output_interactions, index=False)
print(f"drug_interactions.csv saved -> {len(out)} interactions")

# ── 3. Verify ──────────────────────────────────────────────────
verify = pd.read_csv(output_interactions)
print(f"\nVerification:")
print(f"  Rows: {len(verify)}")
print(f"  Columns: {list(verify.columns)}")
print(f"  Severity codes: {verify['severity_code'].unique()}")
print(f"  Sample:")
print(verify.head(3).to_string())

print("\n" + "="*50)
print("SUCCESS!")
print("="*50)
print("\nNow copy these to Java resources:")
print("  " + output_drug_info)
print("  " + output_interactions)