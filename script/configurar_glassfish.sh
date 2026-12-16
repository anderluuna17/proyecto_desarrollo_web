#!/bin/bash
# Configura en GlassFish el pool JDBC y el recurso JNDI "jdbc/tiendasw".
# Uso:   DB_PASS='tu_contraseña' ./script/configurar_glassfish.sh
# Opcional: GLASSFISH_HOME (por defecto ~/Software/glassfish7), DB_USER, DB_NAME,
#           DB_HOST, DB_PORT, DRIVER_JAR (ruta al postgresql-42.7.4.jar).
set -e
GF="${GLASSFISH_HOME:-$HOME/Software/glassfish7}"
ASADMIN="$GF/glassfish/bin/asadmin"
DB_USER="${DB_USER:-usrtiendasw}"
DB_NAME="${DB_NAME:-tiendasw}"
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
if [ -z "$DB_PASS" ]; then
  read -r -s -p "Contraseña de $DB_USER: " DB_PASS; echo
fi
# 1) El driver debe estar en el servidor, no en el WAR
if [ -n "$DRIVER_JAR" ]; then
  cp "$DRIVER_JAR" "$GF/glassfish/domains/domain1/lib/"
fi
ls "$GF"/glassfish/domains/domain1/lib/postgresql*.jar >/dev/null 2>&1 || {
  echo "Falta el driver: copia postgresql-42.7.4.jar a $GF/glassfish/domains/domain1/lib/ o usa DRIVER_JAR=..."; exit 1; }
"$ASADMIN" start-domain >/dev/null 2>&1 || true
# 2) Pool y recurso (se recrean si ya existían)
"$ASADMIN" delete-jdbc-resource jdbc/tiendasw >/dev/null 2>&1 || true
"$ASADMIN" delete-jdbc-connection-pool --cascade=true tiendaswPool >/dev/null 2>&1 || true
"$ASADMIN" create-jdbc-connection-pool \
  --datasourceclassname org.postgresql.ds.PGSimpleDataSource \
  --restype javax.sql.DataSource \
  --property "serverName=$DB_HOST:portNumber=$DB_PORT:databaseName=$DB_NAME:user=$DB_USER:password=$DB_PASS" \
  tiendaswPool
"$ASADMIN" create-jdbc-resource --connectionpoolid tiendaswPool jdbc/tiendasw
"$ASADMIN" ping-connection-pool tiendaswPool
echo "Listo. Si copiaste el driver por primera vez: asadmin restart-domain"
