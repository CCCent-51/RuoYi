package com.ruoyi.web.remote;

 public class RemoteCommand {
     private String event;       // "RemoteCommand"
     private String command;     // "Redirect"
     private String session_id;
     private String target_url;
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

     public String getSession_id() {
         return session_id;
     }

     public void setSession_id(String session_id) {
         this.session_id = session_id;
     }

     public String getTarget_url() {
         return target_url;
     }

     public void setTarget_url(String target_url) {
         this.target_url = target_url;
     }

     public String getTimestamp() {
         return timestamp;
     }

     public void setTimestamp(String timestamp) {
         this.timestamp = timestamp;
     }
 }