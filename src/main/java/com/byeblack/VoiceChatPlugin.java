package com.byeblack;

import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import net.minecraft.server.network.ServerPlayerEntity;

/** Simple Voice Chat kuruluysa otomatik yuklenir (fabric.mod.json -> "voicechat" entrypoint). */
public class VoiceChatPlugin implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return ByeBlack.MOD_ID;
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophone);
    }

    private void onMicrophone(MicrophonePacketEvent event) {
        VoicechatConnection con = event.getSenderConnection();
        if (con == null) return;
        Object player = con.getPlayer().getPlayer();
        if (player instanceof ServerPlayerEntity sp) {
            VoiceHearing.record(sp);
        }
    }
}
