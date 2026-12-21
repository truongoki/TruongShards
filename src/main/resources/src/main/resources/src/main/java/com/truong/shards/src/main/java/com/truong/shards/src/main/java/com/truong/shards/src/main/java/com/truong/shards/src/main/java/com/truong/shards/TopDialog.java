package com.truong.shards;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Hien thi bang xep hang bang Dialog UI cua Minecraft. */
public final class TopDialog {

    private TopDialog() { }

    public static void show(Player player, TruongShards plugin, ShardManager manager,
                            List<Map.Entry<UUID, Long>> top) {
        TextColor purple = TextColor.fromHexString(plugin.color());
        if (purple == null) purple = TextColor.fromHexString("#7B1FA2");

        Component title = Component.text("TOP SHARDS", purple, TextDecoration.BOLD);

        List<DialogBody> body = new ArrayList<>();
        if (top.isEmpty()) {
            body.add(DialogBody.plainMessage(Component.text("Chua co ai co shards.", TextColor.fromHexString("#AAAAAA"))));
        } else {
            int rank = 1;
            for (Map.Entry<UUID, Long> e : top) {
                Component line = Component.text("#" + rank + "  ", TextColor.fromHexString("#FFD54F"))
                        .append(Component.text(manager.nameOf(e.getKey()), TextColor.fromHexString("#FFFFFF")))
                        .append(Component.text("   -   ", TextColor.fromHexString("#777777")))
                        .append(Component.text(String.valueOf(e.getValue()), purple, TextDecoration.BOLD))
                        .append(Component.text(" shards", purple));
                body.add(DialogBody.plainMessage(line));
                rank++;
            }
        }

        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(title)
                        .canCloseWithEscape(true)
                        .body(body)
                        .build())
                .type(DialogType.notice(
                        ActionButton.builder(MiniMessage.miniMessage().deserialize("<white>Dong"))
                                .build())));

        player.showDialog(dialog);
    }
}
