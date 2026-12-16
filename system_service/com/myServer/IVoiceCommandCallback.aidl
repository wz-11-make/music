package com.myServer;

oneway interface IVoiceCommandCallback {
    void onVoiceCommand(String jsonCommand);
}
