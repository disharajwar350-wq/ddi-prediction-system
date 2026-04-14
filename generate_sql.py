import pandas as pd

print("Reading CSVs...")
drugs_df = pd.read_csv(
    r'C:\Users\HP\Desktop\Medicine_AI_Project\drug_info.csv')
interactions_df = pd.read_csv(
    r'C:\Users\HP\Desktop\Medicine_AI_Project\drug_interactions.csv')

output = r'C:\Users\HP\Desktop\Medicine_AI_Project\load_data.sql'

severity_map = {0: 'UNKNOWN', 1: 'DECREASE', 2: 'INCREASE', 3: 'CAUSE'}
desc_map = {
    0: 'Unknown interaction.',
    1: 'One drug decreases the effect of the other.',
    2: 'One drug increases the risk or effect of the other.',
    3: 'Combination may cause adverse effects.'
}

with open(output, 'w', encoding='utf-8') as f:
    f.write("USE ddi_db;\n")
    f.write("SET FOREIGN_KEY_CHECKS = 0;\n")
    f.write("SET SQL_MODE = '';\n\n")

    # ── Drug inserts ──────────────────────────────
    f.write("-- Insert drugs\n")
    for i, row in drugs_df.iterrows():
        name = str(row['name']).replace("'", "\\'")
        db_id = f"DB_{i:05d}"
        f.write(
            f"INSERT INTO drug (name, smiles, drugbank_id) "
            f"VALUES ('{name}', '', '{db_id}');\n"
        )

    f.write("\n-- Insert interactions\n")

    # ── Interaction inserts ───────────────────────
    # Build name->id map
    name_to_id = {
        str(row['name']).lower(): i + 1
        for i, row in drugs_df.iterrows()
    }

    count = 0
    for _, row in interactions_df.iterrows():
        a = str(row['drugA']).strip().lower()
        b = str(row['drugB']).strip().lower()
        code = int(row['severity_code'])
        id_a = name_to_id.get(a)
        id_b = name_to_id.get(b)
        if id_a is None or id_b is None:
            continue
        sev = severity_map.get(code, 'UNKNOWN')
        desc = desc_map.get(code, 'Unknown.').replace("'", "\\'")
        f.write(
            f"INSERT INTO interaction "
            f"(drug1_id, drug2_id, severity, description, created_at) "
            f"VALUES ({id_a}, {id_b}, '{sev}', '{desc}', NOW());\n"
        )
        count += 1

    f.write("\nSET FOREIGN_KEY_CHECKS = 1;\n")

print(f"Done! {len(drugs_df)} drugs, {count} interactions")
print(f"SQL file: {output}")