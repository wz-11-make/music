package com.myServer;

interface ISystemController {
    String executeCommand(String jsonCommand);
    void registerCallback(IVoiceCommandCallback callback);
}
