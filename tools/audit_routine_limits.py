"""Audita rutinas y crea respaldo local; nunca modifica Firestore."""
import argparse
import datetime
import json
import os
from pathlib import Path
import subprocess
import urllib.request

PROJECT = "gymmate-jsbv99"


def classify(document):
    try:
        routine = json.loads(document["fields"]["data"]["stringValue"])
        exercises = routine["exercises"]
        if not isinstance(exercises, list):
            return "revisar"
        sets = [item["sets"] for item in exercises]
        if any(type(value) is not int for value in sets):
            return "revisar"
        return "excede" if len(exercises) > 10 or any(value > 6 for value in sets) else "dentro"
    except (KeyError, TypeError, ValueError):
        return "revisar"


def audit(documents, output_dir):
    summary = {"dentro": 0, "excede": 0, "revisar": 0}
    entries = []
    for document in documents:
        result = classify(document)
        summary[result] += 1
        if result != "dentro":
            entries.append({"ruta": document.get("name", ""), "resultado": result})
    output_dir.mkdir(parents=True, exist_ok=False)
    with (output_dir / "rutinas-respaldo.json").open("x", encoding="utf-8") as stream:
        json.dump(documents, stream, ensure_ascii=False, indent=2)
    with (output_dir / "informe.json").open("x", encoding="utf-8") as stream:
        json.dump({"proyecto": PROJECT, "resumen": summary, "documentos": entries}, stream, ensure_ascii=False, indent=2)
    return summary


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--confirmar-lectura", action="store_true", help="Lee todas las rutinas del proyecto indicado")
    args = parser.parse_args()
    if not args.confirmar_lectura:
        parser.error("Indica --confirmar-lectura para realizar la auditoría de solo lectura")
    token = subprocess.run(["gcloud.cmd" if os.name == "nt" else "gcloud", "auth", "print-access-token"],
                           check=True, capture_output=True, text=True).stdout.strip()
    url = f"https://firestore.googleapis.com/v1/projects/{PROJECT}/databases/(default)/documents:runQuery"
    query = {"structuredQuery": {"from": [{"collectionId": "routines", "allDescendants": True}]}}
    request = urllib.request.Request(url, data=json.dumps(query).encode(), method="POST",
        headers={"Authorization": "Bearer " + token, "Content-Type": "application/json"})
    with urllib.request.urlopen(request, timeout=60) as response:
        result = json.load(response)
    documents = [entry["document"] for entry in result if "document" in entry]
    timestamp = datetime.datetime.now(datetime.timezone.utc).strftime("%Y%m%dT%H%M%S%fZ")
    base = Path(os.environ.get("LOCALAPPDATA", Path.home())) / "GymMate" / "respaldos"
    destination = base / timestamp
    summary = audit(documents, destination)
    print("Resumen:", json.dumps(summary, ensure_ascii=False))
    print("Respaldo e informe privados:", destination)
    print("No se modificó ni eliminó ningún documento.")


if __name__ == "__main__":
    main()
