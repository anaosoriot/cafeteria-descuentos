#!/bin/sh
# Ejecuta la aplicacion. El driver sqlite-jdbc-x.y.z.jar debe estar en lib/
java -cp "bin:lib/*" cafeteria.Main "$@"
