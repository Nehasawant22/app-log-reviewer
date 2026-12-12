# **app-log-reviewer Backend Application**
End-to-end implementation of web application by using java, Spring AI, Spring Boot, Ollama

An AI-Powered application that analyzes java and spring boot application logs using a locally running Ollama model.
The Application accepts log files through REST APIs, identifies errors, groups repeated exceptions, and generates structured JSON containing root causes, severity levels
and suggested fixes.

### References:
- [https://spring.io/guides/gs/spring-boot](https://medium.com/version-1/building-a-generative-ai-application-with-spring-ai-dce717e38526)

### Working with java ai  system in your IDE
**Prerequisites :**

The following items should be installed in your system:
- Java 17 or newer (full JDK, not a JRE)
- Ollama
- Llama3.2
- Postman
- Git command line tool
-	Your preferred IDE
-	Eclipse with the m2e plugin. Note: when m2e is available, there is an m2 icon in Help -> About dialog. If m2e is not there, follow the install process here
-	Spring Tools Suite (STS)
-	IntelliJ IDEA
-	VS Code
 **Install Ollama **
 	Download Ollama from :
 	[https://](https://ollama.com/download/windows)

 	**Steps to run:**

-	On the command line run:
git clone https://github.com/Nehasawant22/app-log-reviewer.git
-	Inside Eclipse or STS:
Open the project via File -> Import -> Maven -> Existing Maven project, then select the root directory of the cloned repo.

-	Then either build on the command line ./mvnw generate-resources or use the Eclipse launcher (right-click on project and Run As -> Maven install) to generate the CSS. Run the application's main method by right-clicking on it and choosing Run As -> Java Application.
-	Inside IntelliJ IDEA:
In the main menu, choose File -> Open and select the banking-system pom.xml. Click on the Open button.
-	CSS files are generated from the Maven build. You can build them on the command line ./mvnw generate-resources or right-click on the banking-system project then Maven -> Generates sources and Update Folders.
-	A run configuration named BankingSystemApplication should have been created for you if you're using a recent Ultimate version. Otherwise, run the application by right-clicking on the BankingSystemApplication main class and choosing Run BankingSystemApplication.
-	Navigate to the Banking System Application
  Visit **http://localhost:8080** in your browser.


**sample postman requests**

curl --location 'http://localhost:8080/api/ai/explain' \
--header 'Content-Type: application/json' \
--data '{
    "code": "public int divide(int a, int b){ return a / b; }"
}
'

**Sample Response :**

