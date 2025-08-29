FROM image-registry.openshift-image-registry.svc:5000/eap-corp-eapimage-dev/tomcat9:ecp-v24.02-openjdk8-1.8.0.402-tomcat9-9.0.85-eapm-1.45.0

COPY /target/*.war /webapps/

WORKDIR /
USER root
ADD /lib/security/cacerts/ha_trial.rootca1.crt /
ADD /lib/security/cacerts/ha_trial.entrca3.crt /

CMD ["catalina.sh", "run"]

RUN keytool -importcert -keystore $JAVA_HOME/jre/lib/security/cacerts -file ha_trial.rootca1.crt -alias trialrootca1 -storepass changeit -noprompt
RUN keytool -importcert -keystore $JAVA_HOME/jre/lib/security/cacerts -file ha_trial.entrca3.crt -alias trialentrca3 -storepass changeit -noprompt

