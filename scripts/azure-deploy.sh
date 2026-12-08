#!/usr/bin/env bash
# Creează un VM Ubuntu în Azure și pornește ChargeGrid cu Docker Compose, fără SSH (cloud-init).
# Rulează în Azure Cloud Shell (Bash): bash scripts/azure-deploy.sh
set -euo pipefail

RG=${RG:-chargegrid-spaincentral}
VM=${VM:-chargegrid-vm}
LOC=${LOC:-spaincentral}  # Azure for Students permite doar câteva regiuni UE
SIZE=${SIZE:-Standard_B2s_v2}  # 2 vCPU, 8 GB; B2s nu are capacitate în regiunile de student
REPO=${REPO:-https://github.com/CapitanAlunaFiarta/spt-chargegrid.git}

rnd() { openssl rand -hex 16; }
ADMIN_PASSWORD=$(rnd)
OPERATOR_PASSWORD=$(rnd)

INIT=$(mktemp)
cat > "$INIT" <<EOF
#cloud-config
swap:
  filename: /swapfile
  size: 2147483648
write_files:
  - path: /root/chargegrid.env
    permissions: '0600'
    content: |
      MYSQL_ROOT_PASSWORD=$(rnd)
      DB_PASSWORD=$(rnd)
      JWT_SECRET=$(rnd)$(rnd)
      ADMIN_PASSWORD=$ADMIN_PASSWORD
      OPERATOR_PASSWORD=$OPERATOR_PASSWORD
runcmd:
  - curl -fsSL https://get.docker.com | sh
  - git clone $REPO /opt/chargegrid
  - cp /root/chargegrid.env /opt/chargegrid/.env
  - cd /opt/chargegrid && docker compose up -d --build
EOF

az group create --name "$RG" --location "$LOC" -o none
az vm create --resource-group "$RG" --name "$VM" --location "$LOC" --image Ubuntu2404 --size "$SIZE" \
  --admin-username azureuser --generate-ssh-keys --public-ip-sku Standard --custom-data "$INIT" -o none
az vm open-port --resource-group "$RG" --name "$VM" --port 8080 -o none
IP=$(az vm show -d --resource-group "$RG" --name "$VM" --query publicIps -o tsv)
rm -f "$INIT"

echo
echo "Gata. Build-ul pe VM durează ~10 minute, apoi: http://$IP:8080"
echo "admin@chargegrid.ro     / $ADMIN_PASSWORD"
echo "operator@chargegrid.ro  / $OPERATOR_PASSWORD"
echo "Oprire (nu consumă credit): az vm deallocate -g $RG -n $VM"
