FROM apache/hive:3.1.3
USER root
COPY mysql-connector-java-8.0.28.jar /opt/hive/lib/mysql-connector-java-8.0.28.jar
RUN chmod 644 /opt/hive/lib/mysql-connector-java-8.0.28.jar
USER hive
