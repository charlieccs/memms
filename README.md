Change log
==========

| Version | Date         | Author       | Description                                                                    
| ------- | -----------  | ------------ | -----------------------------------------------------------------------------------------------------------------------------------------|
| v1.0.0  | 10 Aug 2023  | Simon LAM    | Sample application for using EAP image with eAPM                                               |
| v1.0.1  | 21 Sep 2023  | Simon LAM    | Update openjdk8 tomcat image version to v23.08.1 for Elastic APM bug fix      |
| v1.0.2  | 14 Nov 2023  | Simon LAM    | Update openjdk8 tomcat image version to v23.11 for Nov image release      |
| v1.0.3  | 09 Feb 2024  | Simon LAM    | Update openjdk8 tomcat image version to v24.02 for Feb image release      |

Introduction
==========
This is a sample application to adopt eAPM service in OCP4 HA private cloud.
Sample deployment to eap-corp-eapsvc-dev using CICD pipeline.

For testing on your team's namespace, below create and modify:

1. Raise request to setup CICD pipeline (EA1)
Ref : http://cnaf.home/Cloud%20Native%20Application%20Framework/Platform%20Pattern/CICD/Private_Cloud_Development/Getting_Start_Mode2_Openshift.html

2. Update paasPipeline.yaml to your namepsace according to the guideline from EA1:
Ref : http://cnaf.home/Cloud%20Native%20Application%20Framework/Platform%20Pattern/CICD/Private_Cloud_Development/Openshift_Deployment_Guide.html

3. Update eap-samplewar-app.properties
Update PV_CLAIM_NAME to the Presistent voulume claim name in your namespace. 
For APM_URL, please use !!EAP/##env##/HA-OPENSHIFT/EAPM/URL!! for HA CLOUD.

4. Update eap-samplewar-app-template.yaml
Update alert.project-code according to your team. 

Run the CICD pipeline deployment for test and verification. 

