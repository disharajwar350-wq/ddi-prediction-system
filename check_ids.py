import pandas as pd
import mysql.connector

print("Connecting to MySQL...")
conn = mysql.connector.connect(
    host='localhost',
    user='root',
    password='root',
    database='ddi_db'
)
cursor = conn.cursor()

# Load both files
drug_info = pd.read_csv(
    r'C:\Users\HP\Desktop\Medicine_AI_Project\data\drug_information_1258.csv')
drug_names = pd.read_csv(
    r'C:\Users\HP\Desktop\Medicine_AI_Project\drug_info.csv')

# Merge to get real IDs
merged = drug_names.merge(
    drug_info[['id', 'name']],
    on='name', how='left')

print(f"Updating {len(merged)} drug IDs...")

updated = 0
for _, row in merged.iterrows():
    cursor.execute(
        "UPDATE drug SET drugbank_id = %s "
        "WHERE name = %s",
        (row['id'], row['name'])
    )
    updated += 1

conn.commit()
cursor.close()
conn.close()

print(f"✅ Updated {updated} drugs with real DrugBank IDs!")
print("Sample:")
print(merged[['name', 'id']].head(5).to_string())