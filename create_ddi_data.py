import pandas as pd
import os
import urllib.request

os.makedirs('data', exist_ok=True)
os.makedirs('data/drug_bank', exist_ok=True)

print("Downloading DDI dataset...")

# Working URL from Kaggle mirror / GitHub
urls = [
    "https://raw.githubusercontent.com/kexinhuang12345/CASTER/master/DDE/data/ddi_train.csv",
    "https://raw.githubusercontent.com/ReML-AI/DDI/main/data/ddi.csv",
]

df = None
for url in urls:
    try:
        print(f"Trying: {url}")
        df = pd.read_csv(url)
        print(f"✅ Success! Shape: {df.shape}")
        break
    except Exception as e:
        print(f"❌ Failed: {e}")

if df is None:
    # Generate synthetic DDI data as fallback (for project demo)
    print("⚠️ Using synthetic data for project demo...")
    import numpy as np
    np.random.seed(42)
    n = 1000
    
    smiles_examples = [
        "CC(=O)Oc1ccccc1C(=O)O",  # Aspirin
        "CC12CCC3C(C1CCC2O)CCC4=CC(=O)CCC34C",  # Steroid
        "c1ccc2c(c1)cc1ccc3cccc4ccc2c1c34",  # Polycyclic
        "CN1CCC[C@H]1c2cccnc2",  # Nicotine-like
        "CC(C)Cc1ccc(cc1)[C@@H](C)C(=O)O",  # Ibuprofen
    ]
    
    df = pd.DataFrame({
        'Drug1_ID': [f'DB{str(i).zfill(5)}' for i in range(n)],
        'Drug2_ID': [f'DB{str(i+1000).zfill(5)}' for i in range(n)],
        'Drug1_SMILES': np.random.choice(smiles_examples, n),
        'Drug2_SMILES': np.random.choice(smiles_examples, n),
        'Y': np.random.randint(0, 5, n),  # 5 severity levels
        'interaction_type': np.random.choice(
            ['major', 'moderate', 'minor', 'contraindicated', 'none'], n
        )
    })
    print(f"✅ Synthetic dataset created. Shape: {df.shape}")

# Save to all needed locations
df.to_csv('data/ddi_full.csv', index=False)
df.to_csv('data/drug_info.csv', index=False)
df.to_csv('data/drug_bank/drug_info.csv', index=False)

print("\n✅ All files saved:")
print("   - data/ddi_full.csv")
print("   - data/drug_info.csv")  
print("   - data/drug_bank/drug_info.csv")
print(f"\nDataset shape: {df.shape}")
print(df.head())