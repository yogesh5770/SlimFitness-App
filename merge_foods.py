import json

with open('food_seed.json', 'r') as f1:
    data1 = json.load(f1)

with open('food_seed_extra.json', 'r') as f2:
    data2 = json.load(f2)

# Merge
data1.update(data2)

# Save Mega
with open('food_mega.json', 'w') as f3:
    json.dump(data1, f3, indent=2)

print(f"Merged {len(data1)} foods into food_mega.json")
