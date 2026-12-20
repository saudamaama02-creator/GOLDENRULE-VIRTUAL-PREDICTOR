import json
from pathlib import Path

FILE = Path("data/matches.json")

def load():
    if not FILE.exists():
        return []
    try:
        return json.loads(FILE.read_text())
    except json.JSONDecodeError:
        return []

matches = load()

league = input("League ID (10839 or 10840): ").strip()
if league not in ["10839", "10840"]:
    print("Invalid league ID.")
    raise SystemExit

home = input("Home team: ").strip()
away = input("Away team: ").strip()

try:
    home_goals = int(input("Home goals: "))
    away_goals = int(input("Away goals: "))
    if home_goals < 0 or away_goals < 0:
        raise ValueError
except ValueError:
    print("Enter valid non-negative goal numbers.")
    raise SystemExit

matches.append({
    "league": league,
    "home": home,
    "away": away,
    "home_goals": home_goals,
    "away_goals": away_goals
})

FILE.parent.mkdir(parents=True, exist_ok=True)
FILE.write_text(json.dumps(matches, indent=2))

print("Match saved successfully!")
print("Total recorded matches:", len(matches))
