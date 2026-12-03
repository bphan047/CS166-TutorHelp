#!/bin/bash
export CLASSPATH=$CLASSPATH:$PWD/pg73jdbc3.jar:$PWD/jbcrypt-0.4.jar
javac EmbeddedSQL.java || return 1
java EmbeddedSQL ${USER}_project_DB $PGPORT $USER