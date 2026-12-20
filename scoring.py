import json
from pathlib import Path

FILE = Path("data/matches.json")

def run():
    if not FILE.exists():
        print("No match data found.")
        return

    matches = json.loads(FILE.read_text())

    league = input("Enter league ID (10839 or 10840): ").strip()
    if league not in ("10839", "10840"):
        print("Invalid league ID.")
        return

    games = [m for m in matches if m["league"] == league]

    print("\nGOLDENRULE HISTORICAL ANALYSIS")
    print("=" * 35)

    if len(games) < 10:
        print(f"Only {len(games)} matches recorded.")
        print("At least 10 are required for this basic report.")
        return

    total = len(games)
    btts = sum(m["home_goals"] > 0 and m["away_goals"] > 0 for m in games)
    over25 = sum(m["home_goals"] + m["away_goals"] > 2 for m in games)
    draws = sum(m["home_goals"] == m["away_goals"] for m in games)

    print("Matches:", total)
    print(f"BTTS historical frequency: {btts / total * 100:.1f}%")
    print(f"Over 2.5 historical frequency: {over25 / total * 100:.1f}%")
    print(f"Draw historical frequency: {draws / total * 100:.1f}%")
    print("\nThese are historical frequencies, not reliable betting probabilities.")

if __name__ == "__main__":
    run()
