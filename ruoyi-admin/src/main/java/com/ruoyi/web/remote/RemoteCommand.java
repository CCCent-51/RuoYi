package com.ruoyi.web.remote;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteCommand {
     private String event;
     private String session_id;
     private String target_url;
     private String timestamp;
     private String command;

}