import json
from pathlib import Path

BASE = Path(__file__).parent
MATCH_FILE = BASE / "data" / "matches.json"

def load_matches():
    try:
        return json.loads(MATCH_FILE.read_text())
    except (FileNotFoundError, json.JSONDecodeError):
        return []

def show_summary():
    matches = load_matches()
    print("\nGOLDENRULE VIRTUAL PREDICTOR")
    print("=" * 35)
    print("Matches recorded:", len(matches))
    print("Supported leagues: 10839, 10840")
    print("Markets: Over/Under, BTTS, 1X2, Double Chance")
    print("\nHistorical results are not guarantees of future outcomes.")

if __name__ == "__main__":
    show_summary()
