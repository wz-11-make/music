package com.myServer;

import com.myServer.IVoiceCommandCallback;

interface ISystemController {
    String executeCommand(String jsonCommand);
    void registerCallback(IVoiceCommandCallback callback);
}
