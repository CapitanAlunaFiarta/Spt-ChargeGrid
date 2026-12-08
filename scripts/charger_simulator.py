#!/usr/bin/env python3
"""Simulator de încărcător ChargeGrid (inspirat de OCPP: StatusNotification și MeterValues).

Trimite mesajele unei stații fizice prin API-ul REST, autentificat ca operator.
Folosește doar biblioteca standard Python 3.

Exemple:
  python charger_simulator.py status 3 OUT_OF_SERVICE      # schimbă starea conectorului 3
  python charger_simulator.py charge 5 --kwh 24.5          # contorizează sesiunea 5, apoi o oprește
"""
import argparse
import json
import os
import sys
import time
import urllib.error
import urllib.request

STATUSES = ["AVAILABLE", "RESERVED", "CHARGING", "OUT_OF_SERVICE"]


def call(base, method, path, body=None, token=None):
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(base + path, data=data, method=method)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=15) as res:
            return json.loads(res.read() or b"null")
    except urllib.error.HTTPError as e:
        sys.exit(f"{method} {path} -> {e.code}: {e.read().decode(errors='replace')}")
    except urllib.error.URLError as e:
        sys.exit(f"Nu mă pot conecta la {base}: {e.reason}")


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--url", default=os.getenv("CHARGEGRID_URL", "http://localhost:8080"), help="adresa api-gateway")
    p.add_argument("--email", default=os.getenv("OPERATOR_EMAIL", "operator@chargegrid.ro"))
    p.add_argument("--password", default=os.getenv("OPERATOR_PASSWORD", "operator123"))
    sub = p.add_subparsers(dest="command", required=True)
    s = sub.add_parser("status", help="StatusNotification: schimbă starea unui conector")
    s.add_argument("connector_id", type=int)
    s.add_argument("status", choices=STATUSES)
    c = sub.add_parser("charge", help="MeterValues: trimite energia unei sesiuni active și o oprește")
    c.add_argument("session_id", type=int)
    c.add_argument("--kwh", type=float, default=20.0, help="energia totală livrată")
    c.add_argument("--steps", type=int, default=5, help="câte citiri de contor se afișează")
    c.add_argument("--interval", type=float, default=1.0, help="secunde între citiri")
    args = p.parse_args()

    token = call(args.url, "POST", "/api/auth/login", {"email": args.email, "password": args.password})["token"]

    if args.command == "status":
        res = call(args.url, "PATCH", f"/api/connectors/{args.connector_id}", {"status": args.status}, token)
        print(f"Conector {res['id']}: {res['status']} ({res['statusUpdatedAt']})")
    else:
        for i in range(1, args.steps + 1):
            print(f"Sesiune {args.session_id}: contor {args.kwh * i / args.steps:.3f} kWh")
            time.sleep(args.interval)
        res = call(args.url, "PATCH", f"/api/sessions/{args.session_id}", {"energyKwh": round(args.kwh, 3)}, token)
        print(f"Sesiune {res['id']} {res['status']}: {res['energyKwh']} kWh, factura {res['invoiceId']}")


if __name__ == "__main__":
    main()
