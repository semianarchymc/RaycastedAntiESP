/*
 * SPDX-License-Identifier: AGPL-3.0-only
 * Copyright © 2026 Cubicake.
 * This file is part of RaycastedAntiESP.
 * RaycastedAntiESP is free software: you can redistribute it and/or modify it under the terms of the GNU Affero General Public License v3.0 only, which can be accessed at https://www.gnu.org/licenses/agpl-3.0.html.
 * See README.md for warranty disclaimer and further information.
 */

package games.cubi.raycastedantiesp.paper.packets;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import games.cubi.raycastedantiesp.core.chunks.BlockInfoResolver;
import games.cubi.raycastedantiesp.packetevents.viewcontrollers.PacketEventsBlockViewController;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import org.bukkit.Material;

import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;

public class PaperPacketEventsBlockViewController extends PacketEventsBlockViewController {
    private static final ResourceLocation NETHER = ResourceLocation.minecraft("the_nether");
    private static final ResourceLocation END = ResourceLocation.minecraft("the_end");

    private final int stoneBlockId = blockId(Material.STONE);
    private final int deepslateBlockId = blockId(Material.DEEPSLATE);
    private final int netherrackBlockId = blockId(Material.NETHERRACK);
    private final int endStoneBlockId = blockId(Material.END_STONE);
    private final IntUnaryOperator overworldDisguise = blockY -> blockY > 0 ? stoneBlockId : deepslateBlockId;
    private final IntUnaryOperator netherDisguise = blockY -> netherrackBlockId;
    private final IntUnaryOperator endDisguise = blockY -> endStoneBlockId;

    public PaperPacketEventsBlockViewController(BlockInfoResolver blockInfoResolver, boolean trackAllBlocks, IntSupplier currentTickSupplier) {
        super(blockInfoResolver, trackAllBlocks, currentTickSupplier);
        PacketEvents.getAPI().getEventManager().registerListener(this, PacketListenerPriority.HIGHEST);
    }

    @Override
    protected IntUnaryOperator getHiddenBlockIds(User viewer) {
        var dimension = viewer.getDimensionType();
        var dimensionName = dimension == null ? null : dimension.getName();
        if (END.equals(dimensionName)) {
            return endDisguise;
        }
        if (NETHER.equals(dimensionName)) {
            return netherDisguise;
        }
        return overworldDisguise;
    }

    private static int blockId(Material material) {
        return SpigotConversionUtil.fromBukkitBlockData(material.createBlockData()).getGlobalId();
    }
}
