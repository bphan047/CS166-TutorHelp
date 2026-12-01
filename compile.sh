#!/bin/sh
export CLASSPATH=$CLASSPATH:$PWD/pg73jdbc3.jar:$PWD/jbcrypt-0.4.jar
javac EmbeddedSQL.java || exit 1
java EmbeddedSQL bphan047_DB $PGPORT $USER
