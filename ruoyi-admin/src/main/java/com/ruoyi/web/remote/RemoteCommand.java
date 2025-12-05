package com.ruoyi.web.remote;

 public class RemoteCommand {
     private String event;       // "RemoteCommand"
     private String command;     // "Redirect"
     private String sessionId;
     private String targetUrl;
     private String timestamp;

     public String getEvent() {
         return event;
     }

     public void setEvent(String event) {
         this.event = event;
     }

     public String getCommand() {
         return command;
     }

     public void setCommand(String command) {
         this.command = command;
     }

     public String getSessionId() {
         return sessionId;
     }

     public void setSessionId(String sessionId) {
         this.sessionId = sessionId;
     }

     public String getTargetUrl() {
         return targetUrl;
     }

     public void setTargetUrl(String targetUrl) {
         this.targetUrl = targetUrl;
     }

     public String getTimestamp() {
         return timestamp;
     }

     public void setTimestamp(String timestamp) {
         this.timestamp = timestamp;
     }
 }