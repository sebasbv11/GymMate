import importlib.util
import json
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location("audit_routine_limits", Path(__file__).resolve().parents[1] / "tools" / "audit_routine_limits.py")
audit = importlib.util.module_from_spec(spec)
spec.loader.exec_module(audit)


def document(name, count, sets):
    return {"name": name, "fields": {"data": {"stringValue": json.dumps({"exercises": [{"sets": sets}] * count})}}}


class AuditTests(unittest.TestCase):
    def test_limits_and_backup_preserve_original_data(self):
        docs = [document("a", 10, 6), document("b", 11, 6), document("c", 1, 7), {"name": "malformed"}]
        with tempfile.TemporaryDirectory() as directory:
            dest = Path(directory) / "backup"
            self.assertEqual({"dentro": 1, "excede": 2, "revisar": 1}, audit.audit(docs, dest))
            self.assertEqual(docs, json.loads((dest / "rutinas-respaldo.json").read_text(encoding="utf-8")))
            self.assertEqual(3, len(json.loads((dest / "informe.json").read_text(encoding="utf-8"))["documentos"]))
            with self.assertRaises(FileExistsError):
                audit.audit(docs, dest)


if __name__ == "__main__":
    unittest.main()
