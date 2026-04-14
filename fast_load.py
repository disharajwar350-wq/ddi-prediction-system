import pandas as pd
import mysql.connector
from datetime import datetime

print("Connecting to MySQL...")
conn = mysql.connector.connect(
    host='localhost',
    user='root',
    password='root',
    database='ddi_db'
)
cursor = conn.cursor()

print("Clearing tables...")
cursor.execute("SET FOREIGN_KEY_CHECKS = 0")
cursor.execute("DELETE FROM interaction")
cursor.execute("DELETE FROM drug")
cursor.execute("SET FOREIGN_KEY_CHECKS = 1")
conn.commit()

# ── Load drugs ────────────────────────────────────────
print("Loading drugs...")
drugs_df = pd.read_csv(
    r'C:\Users\HP\Desktop\Medicine_AI_Project\drug_info.csv')

drug_data = [
    (str(row['name']), '', f"DB_{i:05d}")
    for i, row in drugs_df.iterrows()
]

cursor.executemany(
    "INSERT INTO drug (name, smiles, drugbank_id) VALUES (%s, %s, %s)",
    drug_data
)
conn.commit()
print(f"Loaded {len(drug_data)} drugs")

# ── Build name->id map ────────────────────────────────
cursor.execute("SELECT id, name FROM drug")
name_to_id = {
    row[1].lower(): row[0]
    for row in cursor.fetchall()
}

# ── Load interactions ─────────────────────────────────
print("Loading interactions...")
interactions_df = pd.read_csv(
    r'C:\Users\HP\Desktop\Medicine_AI_Project\drug_interactions.csv')

severity_map = {
    0: 'UNKNOWN',
    1: 'DECREASE',
    2: 'INCREASE',
    3: 'CAUSE'
}
desc_map = {
    0: 'Unknown interaction.',
    1: 'One drug decreases the effect of the other.',
    2: 'One drug increases the risk or effect of the other.',
    3: 'Combination may cause adverse effects.'
}

interaction_data = []
now = datetime.now()

for _, row in interactions_df.iterrows():
    a = str(row['drugA']).strip().lower()
    b = str(row['drugB']).strip().lower()
    code = int(row['severity_code'])
    id_a = name_to_id.get(a)
    id_b = name_to_id.get(b)
    if id_a is None or id_b is None:
        continue
    interaction_data.append((
        id_a, id_b,
        severity_map.get(code, 'UNKNOWN'),
        desc_map.get(code, 'Unknown.'),
        now
    ))

# Insert in batches of 5000
batch_size = 5000
total = len(interaction_data)
print(f"Inserting {total} interactions in batches of {batch_size}...")

for i in range(0, total, batch_size):
    batch = interaction_data[i:i + batch_size]
    cursor.executemany(
        "INSERT INTO interaction "
        "(drug1_id, drug2_id, severity, description, created_at) "
        "VALUES (%s, %s, %s, %s, %s)",
        batch
    )
    conn.commit()
    print(f"  Inserted {min(i + batch_size, total)}/{total}")

cursor.close()
conn.close()
print("\n✅ Done! All data loaded successfully.")
print(f"  Drugs:        {len(drug_data)}")
print(f"  Interactions: {total}")