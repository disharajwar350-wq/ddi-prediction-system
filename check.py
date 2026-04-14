# check_data.py
import pandas as pd
import numpy as np
import os

print("="*60)
print("🔍 DRUGBANK PROJECT - DATA CHECK")
print("="*60)

# Define paths
base_path = os.getcwd()
data_path = os.path.join(base_path, 'data', 'drug_bank')

print(f"\n📁 Project path: {base_path}")
print(f"📁 Data path: {data_path}")
print("\n" + "-"*60)

# Check if data folder exists
if not os.path.exists(data_path):
    print(f"❌ Data folder not found at: {data_path}")
    print("Please make sure your data is in the correct location")
    exit()

# List all files in data folder
print("\n📂 Files in data/drug_bank/:")
files = os.listdir(data_path)
for f in files:
    print(f"   - {f}")
print("-"*60)

# Check drug_info.csv
if 'drug_info.csv' in files:
    drug_info = pd.read_csv(os.path.join(data_path, 'drug_info.csv'))
    print(f"\n✅ drug_info.csv found")
    print(f"   Shape: {drug_info.shape}")
    print(f"   Columns: {drug_info.columns.tolist()}")
    if 'smiles' in drug_info.columns:
        print(f"   ✓ Has SMILES column")
        print(f"   Sample SMILES: {drug_info['smiles'].iloc[0][:50]}...")
    elif 'SMILES' in drug_info.columns:
        print(f"   ✓ Has SMILES column (uppercase)")
        print(f"   Sample SMILES: {drug_info['SMILES'].iloc[0][:50]}...")
    else:
        print(f"   ❌ No SMILES column found")
else:
    print("\n❌ drug_info.csv not found")

# Check drug_interactions.csv
if 'drug_interactions.csv' in files:
    interactions = pd.read_csv(os.path.join(data_path, 'drug_interactions.csv'))
    print(f"\n✅ drug_interactions.csv found")
    print(f"   Shape: {interactions.shape}")
    print(f"   Columns: {interactions.columns.tolist()}")
    
    # Check for severity
    severity_cols = [col for col in interactions.columns if 'severity' in col.lower() or 'class' in col.lower()]
    if severity_cols:
        print(f"   ✓ Severity columns found: {severity_cols}")
        print(f"   Severity values: {interactions[severity_cols[0]].unique()}")
    else:
        print(f"   ⚠️ No severity column found")
        
        # Check if description exists
        if 'description' in interactions.columns:
            print(f"   ✓ Has description column - can extract severity")
            print(f"   Sample description: {interactions['description'].iloc[0][:100]}...")
        else:
            print(f"   ❌ No description column either")
else:
    print("\n❌ drug_interactions.csv not found")

# Check X.npy and y.npy
if 'X.npy' in files and 'y.npy' in files:
    X = np.load(os.path.join(data_path, 'X.npy'), allow_pickle=True)
    y = np.load(os.path.join(data_path, 'y.npy'), allow_pickle=True)
    print(f"\n✅ X.npy and y.npy found")
    print(f"   X shape: {X.shape}")
    print(f"   X type: {X.dtype}")
    print(f"   y shape: {y.shape}")
    print(f"   y type: {y.dtype}")
    print(f"   Unique y values: {np.unique(y)}")
else:
    print("\n❌ X.npy or y.npy not found")

# Check if other important files exist
if 'structure links.csv' in files:
    structures = pd.read_csv(os.path.join(data_path, 'structure links.csv'))
    print(f"\n✅ structure links.csv found")
    print(f"   Shape: {structures.shape}")
    print(f"   Columns: {structures.columns.tolist()}")

print("\n" + "="*60)
print("\n🔧 Checking Python packages...")
print("-"*60)

# Check for required packages
packages_needed = {
    'pandas': 'pd',
    'numpy': 'np', 
    'torch': 'torch',
    'tensorflow': 'tf',
    'rdkit': 'rdkit'
}

for package, alias in packages_needed.items():
    try:
        __import__(package)
        print(f"✅ {package} installed")
    except ImportError:
        print(f"❌ {package} NOT installed")

print("="*60)