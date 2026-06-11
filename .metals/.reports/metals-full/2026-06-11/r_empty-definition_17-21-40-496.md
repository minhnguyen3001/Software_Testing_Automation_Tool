error id: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/model/ReviewResponse.java:java/util/List#
file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/model/ReviewResponse.java
empty definition using pc, found symbol in pc: java/util/List#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 62
uri: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/model/ReviewResponse.java
text:
```scala
package edu.depaul.se331.chatbot.model;

import java.util.List@@;


public class ReviewResponse {

    private String filename;
    private int overallScore;
    private String summary;
    private List<String> bugs;
    private List<String> styleIssues;
    private List<String> bestPractices;
    private List<String> positives;

    public ReviewResponse() {}

    public ReviewResponse(String filename, int overallScore, String summary,
                          List<String> bugs, List<String> styleIssues,
                          List<String> bestPractices, List<String> positives) {
        this.filename      = filename;
        this.overallScore  = overallScore;
        this.summary       = summary;
        this.bugs          = bugs;
        this.styleIssues   = styleIssues;
        this.bestPractices = bestPractices;
        this.positives     = positives;
    }

    public static ReviewResponse error(String filename, String message) {
        return new ReviewResponse(filename, 0, message,
                List.of(), List.of(), List.of(), List.of());
    }

    public String       getFilename()       { return filename; }
    public void         setFilename(String v){ filename = v; }
    public int          getOverallScore()   { return overallScore; }
    public void         setOverallScore(int v){ overallScore = v; }
    public String       getSummary()        { return summary; }
    public void         setSummary(String v){ summary = v; }
    public List<String> getBugs()           { return bugs; }
    public void         setBugs(List<String> v){ bugs = v; }
    public List<String> getStyleIssues()    { return styleIssues; }
    public void         setStyleIssues(List<String> v){ styleIssues = v; }
    public List<String> getBestPractices()  { return bestPractices; }
    public void         setBestPractices(List<String> v){ bestPractices = v; }
    public List<String> getPositives()      { return positives; }
    public void         setPositives(List<String> v){ positives = v; }
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: java/util/List#