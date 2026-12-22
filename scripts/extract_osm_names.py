
import json
import osmium
from pathlib import Path

INPUT_FILE = "yemen-latest.osm.pbf"
OUTPUT_FILE = "yemen-osm-candidates.json"

records = []
seen = set()

NEIGHBORHOOD_TYPES = {
    "neighbourhood",
    "quarter",
    "suburb"
}

SETTLEMENT_TYPES = {
    "locality",
    "hamlet",
    "isolated_dwelling"
}


class YemenNameExtractor(osmium.SimpleHandler):

    def process(self, obj, object_type):

        tags = obj.tags

        name = tags.get("name", "")
        name_ar = tags.get("name:ar", "")
        name_en = tags.get("name:en", "")
        place = tags.get("place", "")

        if not (name or name_ar or name_en):
            return

        if place in NEIGHBORHOOD_TYPES:
            category = "neighborhood_candidate"

        elif place in SETTLEMENT_TYPES:
            category = "settlement_candidate"

        else:
            return

        object_id = f"{object_type}/{obj.id}"

        if object_id in seen:
            return

        seen.add(object_id)

        records.append({
            "source": "OpenStreetMap",
            "source_id": object_id,
            "category_candidate": category,
            "source_place_type": place,
            "name": name,
            "name_ar": name_ar,
            "name_en": name_en,
            "verified": False
        })

    def node(self, obj):
        self.process(obj, "node")

    def way(self, obj):
        self.process(obj, "way")

    def relation(self, obj):
        self.process(obj, "relation")


def main():

    print("Starting Yemen data extraction...")

    handler = YemenNameExtractor()
    handler.apply_file(INPUT_FILE)

    output = {
        "version": "1.0",
        "country": "Yemen",
        "country_ar": "الجمهورية اليمنية",
        "source": "OpenStreetMap",
        "license": "ODbL",
        "attribution": "© OpenStreetMap contributors",
        "coordinates_included": False,
        "records": records
    }

    Path(OUTPUT_FILE).write_text(
        json.dumps(
            output,
            ensure_ascii=False,
            indent=2
        ),
        encoding="utf-8"
    )

    print(f"Extraction completed: {len(records)} records")


if __name__ == "__main__":
    main()
