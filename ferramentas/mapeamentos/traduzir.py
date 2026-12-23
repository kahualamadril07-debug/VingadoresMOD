#!/usr/bin/env python3
"""
Tradutor em massa: fontes 1.7.10 (nomes SRG) -> 1.20.1 (MojMap).
Etapas:
 1. SRG -> nome MCP 1.7.10 (fields.csv/methods.csv oficiais)
 2. Renomes de classes/pacotes MC 1.7.10 -> 1.20.1 (tabela curada)
 3. Renomes de metodos/campos MCP -> MojMap (tabela curada, cresce com os erros do CI)
Preserva strings e comentarios intactos (tokenizador simples).
"""
import csv, os, re, sys

BASE = os.path.dirname(os.path.abspath(__file__))
SRC = 'mod-analysis/fisk-src'
DST = 'fisk-forge-1.20.1/src/main/java'

# ---------- 1. SRG -> MCP 1.7.10 ----------
def load_srg():
    tab = {}
    for row in csv.DictReader(open(os.path.join(BASE, 'fields.csv'))):
        tab[row['searge']] = row['name']
    for row in csv.DictReader(open(os.path.join(BASE, 'methods.csv'))):
        tab[row['searge']] = row['name']
    return tab

# ---------- 2. Classes simples (word-boundary, fora de strings/comentarios) ----------
CLASS_RENAMES = {
    # entidades
    'EntityLivingBase': 'LivingEntity',
    'EntityLiving': 'Mob',
    'EntityPlayerMP': 'ServerPlayer',
    'EntityPlayer': 'Player',
    'EntityArrow': 'AbstractArrow',
    'EntityThrowable': 'ThrowableProjectile',
    'EntityFireball': 'AbstractHurtingProjectile',
    'EntityMob': 'Monster',
    'EntityGolem': 'AbstractGolem',
    'EntityTameable': 'TamableAnimal',
    'EntityAnimal': 'Animal',
    'EntityCreature': 'PathfinderMob',
    'EntityAgeable': 'AgeableMob',
    'EntityWaterMob': 'WaterAnimal',
    'EntityFlying': 'FlyingMob',
    'EntityAmbientCreature': 'AmbientCreature',
    'EntityZombie': 'Zombie',
    'EntitySkeleton': 'AbstractSkeleton',
    'EntityCreeper': 'Creeper',
    'EntitySpider': 'Spider',
    'EntityWolf': 'Wolf',
    'EntityIronGolem': 'IronGolem',
    'EntityItem': 'ItemEntity',
    'EntityXPOrb': 'ExperienceOrb',
    'EntityPainting': 'Painting',
    'EntityLightningBolt': 'LightningBolt',
    'EntityMinecart': 'AbstractMinecart',
    'EntityBoat': 'Boat',
    'EnderCrystal': 'EndCrystal',
    'EntityEnderCrystal': 'EndCrystal',
    # mundo
    'WorldServer': 'ServerLevel',
    'WorldClient': 'ClientLevel',
    'World': 'Level',
    'WorldProviderSurface': '',

    'ChunkPrimer': 'ProtoChunk',
    'IBlockAccess': 'BlockGetter',
    'Explosion': 'Explosion',
    # fisica
    'AxisAlignedBB': 'AABB',
    'MovingObjectPosition': 'MovingObjectPosition',
    'Vec3': 'Vec3',
    'MathHelper': 'Mth',
    # blocks/itens
    'BlockPos': 'BlockPos',
    'EnumFacing': 'Direction',
    'EnumFacing$Plane': 'Direction$Plane',
    'CreativeTabs': 'CreativeModeTab',
    'ItemBlock': 'BlockItem',
    'ItemStack': 'ItemStack',
    'Blocks': 'Blocks',
    'Items': 'Items',
    'Material': 'Material',
    # nbt
    'NBTTagCompound': 'CompoundTag',
    'NBTTagList': 'ListTag',
    'NBTTagString': 'StringTag',
    'NBTTagInt': 'IntTag',
    'NBTTagDouble': 'DoubleTag',
    'NBTTagFloat': 'FloatTag',
    'NBTTagByte': 'ByteTag',
    'NBTTagShort': 'ShortTag',
    'NBTTagLong': 'LongTag',
    'NBTTagIntArray': 'IntArrayTag',
    'NBTTagByteArray': 'ByteArrayTag',
    'NBTBase': 'Tag',
    'NBTPrimitive': 'NumericTag',
    # rede
    'PacketBuffer': 'FriendlyByteBuf',
    # efeitos
    'Potion': 'MobEffect',
    'PotionEffect': 'MobEffectInstance',
    'DataWatcher': 'SynchedEntityData',
    # diversos
    'ResourceLocation': 'ResourceLocation',
    'DamageSource': 'DamageSource',
    'StatCollector': 'Language',
    'ChunkCoordinates': 'ChunkPosition',
    'EntityPlayerSP': 'LocalPlayer',
    'EntityOtherPlayerMP': 'RemotePlayer',
    'AbstractClientPlayer': 'AbstractClientPlayer',
    'FontRenderer': 'Font',
    'GuiScreen': 'Screen',
    'ModelBiped': 'HumanoidModel',
    'StatList': 'Stats',
    'ScoreObjective': 'Objective',
    'IScoreObjectiveCriteria': 'ObjectiveCriteria',
    'SharedMonsterAttributes': 'Attributes',
    'EntityItem': 'ItemEntity',
    'TileEntity': 'BlockEntity',
    'EntityPlayerMP': 'ServerPlayer',
    'EntityLivingBase': 'LivingEntity',
    'EntityLiving': 'Mob',
    'EntityPlayer': 'Player',
    'TileEntity': 'BlockEntity',
    'Container': 'AbstractContainerMenu',
    'InventoryBasic': 'SimpleContainer',
    'IInventory': 'Container',
    'Slot': 'Slot',
    'Enchantment': 'Enchantment',
    'EnumEnchantmentType': 'EnchantmentCategory',
    'BiomeGenBase': 'Biome',
    'WorldInfo': 'LevelData',
    'GameRules': 'GameRules',
    'Scoreboard': 'Scoreboard',
    'ScorePlayerTeam': 'PlayerTeam',
    'Team': 'Team',
    'EntityList': 'EntityType',
    'SharedMonsterAttributes': 'Attributes',
    'EntityAttributeInstance': 'AttributeInstance',
    'BaseAttribute': 'Attribute',
    'RangedAttribute': 'RangedAttribute',
    # gui (1.20.1 tem tudo diferente, mas renomeia pra ajudar)
    'ScaledResolution': 'Window',
}

# ---------- 3. Pacotes (imports e referencias totalmente qualificadas) ----------
PACKAGE_RENAMES = [
    # ordem importa: mais especifico primeiro
    (r'net\.minecraft\.client\.resources\.IResourceManager', 'net.minecraft.server.packs.resources.ResourceManager'),
    (r'net\.minecraft\.client\.resources\.IResource\b', 'net.minecraft.server.packs.resources.Resource'),
    (r'net\.minecraft\.client\.gui\.FontRenderer', 'net.minecraft.client.gui.Font'),
    (r'net\.minecraft\.client\.gui\.GuiScreen', 'net.minecraft.client.gui.screens.Screen'),
    (r'net\.minecraft\.client\.gui\.', 'net.minecraft.client.gui.components.'),
    (r'net\.minecraft\.client\.resources\.I18n', 'com.fiskmods.heroes.common.compat.I18n'),
    (r'net\.minecraft\.stats\.StatList', 'net.minecraft.stats.Stats'),
    (r'net\.minecraft\.scoreboard\.ScoreObjective', 'net.minecraft.world.scores.Objective'),
    (r'net\.minecraft\.scoreboard\.IScoreObjectiveCriteria', 'net.minecraft.world.scores.criteria.ObjectiveCriteria'),
    (r'net\.minecraft\.scoreboard\.', 'net.minecraft.world.scores.'),
    (r'net\.minecraft\.command\.CommandBase', 'com.fiskmods.heroes.common.command.CommandBase'),
    (r'net\.minecraft\.command\.ICommand', 'com.fiskmods.heroes.common.command.ICommand'),
    (r'net\.minecraft\.command\.', 'net.minecraft.commands.'),
    (r'net\.minecraft\.entity\.ai\.attributes\.SharedMonsterAttributes', 'net.minecraft.world.entity.ai.attributes.Attributes'),
    (r'net\.minecraft\.client\.renderer\.entity\.RenderPlayer', 'net.minecraft.client.renderer.entity.player.PlayerRenderer'),
    (r'net\.minecraft\.client\.renderer\.entity\.RenderLiving', 'net.minecraft.client.renderer.entity.MobRenderer'),
    (r'net\.minecraft\.client\.renderer\.entity\.', 'net.minecraft.client.renderer.entity.'),
    (r'net\.minecraft\.client\.renderer\.texture\.IIconRegister', 'com.fiskmods.heroes.common.compat.IIconRegister'),
    (r'net\.minecraftforge\.client\.IItemRenderer\.ItemRenderType', 'com.fiskmods.heroes.common.compat.ItemRenderType'),
    (r'net\.minecraftforge\.client\.IItemRenderer', 'com.fiskmods.heroes.common.compat.IItemRenderer'),
    (r'net\.minecraft\.util\.ChunkCoordinates', 'com.fiskmods.heroes.common.compat.ChunkPosition'),
    (r'net\.minecraft\.util\.IIcon\b', 'com.fiskmods.heroes.common.compat.IIcon'),
    (r'net\.minecraft\.util\.IIconRegister', 'com.fiskmods.heroes.common.compat.IIconRegister'),
    (r'net\.minecraft\.client\.renderer\.texture\.IIconRegister', 'com.fiskmods.heroes.common.compat.IIconRegister'),
    (r'net\.minecraft\.client\.renderer\.texture\.', 'net.minecraft.client.renderer.texture.'),
    (r'cpw\.mods\.fml\.common\.FMLCommonHandler', 'com.fiskmods.heroes.common.compat.FMLCommonHandler'),
    (r'cpw\.mods\.fml\.common\.discovery\.ASMDataTable', 'com.fiskmods.heroes.common.compat.ASMDataTable'),
    (r'cpw\.mods\.fml\.common\.event\.FMLConstructionEvent', 'net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent'),
    (r'cpw\.mods\.fml\.common\.event\.', 'net.minecraftforge.fml.event.lifecycle.'),
    (r'net\.minecraft\.entity\.ai\.attributes\.IAttributeInstance', 'net.minecraft.world.entity.ai.attributes.AttributeInstance'),
    (r'net\.minecraft\.entity\.ai\.attributes\.IAttribute\b', 'net.minecraft.world.entity.ai.attributes.Attribute'),
    (r'net\.minecraft\.entity\.ai\.attributes\.', 'net.minecraft.world.entity.ai.attributes.'),
    (r'net\.minecraft\.client\.renderer\.Tessellator', 'com.fiskmods.heroes.client.compat.Tessellator'),
    (r'net\.minecraft\.client\.renderer\.WorldRenderer', 'com.fiskmods.heroes.client.compat.WorldRenderer'),
    (r'net\.minecraft\.client\.renderer\.RenderHelper', 'com.mojang.blaze3d.platform.GlStateManager'),
    (r'net\.minecraft\.command\.ICommandSender', 'com.fiskmods.heroes.common.compat.ICommandSender'),
    (r'net\.minecraft\.command\.CommandBase', 'com.fiskmods.heroes.common.command.CommandBase'),
    (r'net\.minecraft\.command\.', 'net.minecraft.commands.'),
    (r'net\.minecraft\.util\.IChatComponent', 'com.fiskmods.heroes.common.compat.IChatComponent'),
    (r'net\.minecraft\.util\.ChatComponentText', 'com.fiskmods.heroes.common.compat.ChatComponentText'),
    (r'net\.minecraft\.util\.ChatComponentTranslation', 'com.fiskmods.heroes.common.compat.ChatComponentTranslation'),
    (r'net\.minecraft\.util\.ChatStyle', 'com.fiskmods.heroes.common.compat.ChatStyle'),
    (r'net\.minecraft\.util\.EnumChatFormatting', 'com.fiskmods.heroes.common.compat.EnumChatFormatting'),
    (r'net\.minecraft\.util\.IChatComponent\.', 'com.fiskmods.heroes.common.compat.IChatComponent.'),
    (r'net\.minecraft\.stats\.Achievement', 'com.fiskmods.heroes.common.compat.Achievement'),
    (r'net\.minecraft\.stats\.', 'net.minecraft.stats.'),
    (r'net\.minecraft\.world\.storage\.WorldSavedData', 'com.fiskmods.heroes.common.compat.WorldSavedData'),
    (r'net\.minecraftforge\.common\.IExtendedEntityProperties', 'com.fiskmods.heroes.common.compat.IExtendedEntityProperties'),
    (r'net\.minecraftforge\.common\.ISpecialArmor', 'com.fiskmods.heroes.common.compat.ISpecialArmor'),
    (r'net\.minecraft\.client\.renderer\.DestroyBlockProgress', 'com.fiskmods.heroes.common.compat.DestroyBlockProgress'),
    (r'net\.minecraft\.client\.resources\.I18n', 'com.fiskmods.heroes.common.compat.I18n'),
    (r'net\.minecraft\.client\.resources\.', 'net.minecraft.client.resources.language.'),
    (r'net\.minecraft\.client\.model\.ModelBiped', 'net.minecraft.client.model.HumanoidModel'),
    (r'net\.minecraft\.client\.model\.', 'net.minecraft.client.model.'),
    (r'net\.minecraft\.client\.settings\.KeyBinding', 'net.minecraft.client.KeyMapping'),
    (r'net\.minecraftforge\.common\.util\.ForgeDirection', 'com.fiskmods.heroes.common.compat.ForgeDirection'),
    (r'net\.minecraft\.world\.ChunkCoordinates', 'com.fiskmods.heroes.common.compat.ChunkPosition'),
    (r'net\.minecraft\.util\.ChunkPosition', 'com.fiskmods.heroes.common.compat.ChunkPosition'),
    (r'net\.minecraft\.world\.ChunkPosition', 'com.fiskmods.heroes.common.compat.ChunkPosition'),

    (r'net\.minecraft\.entity\.player\.EntityPlayerMP', 'net.minecraft.server.level.ServerPlayer'),
    (r'net\.minecraft\.entity\.player\.EntityPlayer', 'net.minecraft.world.entity.player.Player'),
    (r'net\.minecraft\.entity\.player\.InventoryPlayer', 'net.minecraft.world.entity.player.Inventory'),
    (r'net\.minecraft\.entity\.player\.PlayerCapabilities', 'net.minecraft.world.entity.player.Abilities'),
    (r'net\.minecraft\.entity\.player\.EntityPlayerSP', 'net.minecraft.client.player.LocalPlayer'),
    (r'net\.minecraft\.entity\.player\.EntityOtherPlayerMP', 'net.minecraft.client.player.RemotePlayer'),
    (r'net\.minecraft\.entity\.EntityLivingBase', 'net.minecraft.world.entity.LivingEntity'),
    (r'net\.minecraft\.entity\.EntityLiving', 'net.minecraft.world.entity.Mob'),
    (r'net\.minecraft\.entity\.Entity\b', 'net.minecraft.world.entity.Entity'),
    (r'net\.minecraft\.entity\.DataWatcher', 'net.minecraft.network.syncher.SynchedEntityData'),
    (r'net\.minecraft\.entity\.EntityTracker', 'net.minecraft.server.level.ServerChunkCache.ChunkTracker'),
    (r'net\.minecraft\.entity\.boss\.EntityDragon', 'net.minecraft.world.entity.boss.enderdragon.EnderDragon'),
    (r'net\.minecraft\.entity\.boss\.', 'net.minecraft.world.entity.boss.'),
    (r'net\.minecraft\.entity\.passive\.', 'net.minecraft.world.entity.animal.'),
    (r'net\.minecraft\.entity\.monster\.', 'net.minecraft.world.entity.monster.'),
    (r'net\.minecraft\.entity\.projectile\.', 'net.minecraft.world.entity.projectile.'),
    (r'net\.minecraft\.entity\.item\.', 'net.minecraft.world.entity.item.'),
    (r'net\.minecraft\.entity\.ai\.', 'net.minecraft.world.entity.ai.'),
    (r'net\.minecraft\.entity\.', 'net.minecraft.world.entity.'),
    (r'net\.minecraft\.world\.WorldServer', 'net.minecraft.server.level.ServerLevel'),
    (r'net\.minecraft\.world\.World\b', 'net.minecraft.world.level.Level'),
    (r'net\.minecraft\.world\.EnumSkyBlock', 'net.minecraft.world.level.LightLayer'),
    (r'net\.minecraft\.world\.WorldProvider', 'net.minecraft.world.level.dimension.LevelStem'),
    (r'net\.minecraft\.world\.chunk\.', 'net.minecraft.world.level.chunk.'),
    (r'net\.minecraft\.world\.storage\.WorldSavedData', 'net.minecraft.world.level.saveddata.SavedData'),
    (r'net\.minecraft\.world\.storage\.', 'net.minecraft.world.level.storage.'),
    (r'net\.minecraft\.world\.biome\.BiomeGenBase', 'net.minecraft.world.level.biome.Biome'),
    (r'net\.minecraft\.world\.biome\.', 'net.minecraft.world.level.biome.'),
    (r'net\.minecraft\.world\.gen\.', 'net.minecraft.world.level.levelgen.'),
    (r'net\.minecraft\.world\.explosion\.', 'net.minecraft.world.level.'),
    (r'net\.minecraft\.world\.', 'net.minecraft.world.level.'),
    (r'net\.minecraft\.util\.AxisAlignedBB', 'net.minecraft.world.phys.AABB'),
    (r'net\.minecraft\.util\.Vec3\b', 'net.minecraft.world.phys.Vec3'),
    (r'net\.minecraft\.util\.MovingObjectPosition', 'com.fiskmods.heroes.util.MovingObjectPosition'),
    (r'net\.minecraft\.util\.MathHelper', 'net.minecraft.util.Mth'),
    (r'net\.minecraft\.util\.ResourceLocation', 'net.minecraft.resources.ResourceLocation'),
    (r'net\.minecraft\.util\.EnumFacing', 'net.minecraft.core.Direction'),
    (r'net\.minecraft\.util\.BlockPos', 'net.minecraft.core.BlockPos'),
    (r'net\.minecraft\.util\.DamageSource', 'net.minecraft.world.damagesource.DamageSource'),
    (r'net\.minecraft\.util\.IChatComponent', 'net.minecraft.network.chat.Component'),
    (r'net\.minecraft\.util\.ChatComponentText', 'net.minecraft.network.chat.TextComponent'),
    (r'net\.minecraft\.util\.ChatStyle', 'net.minecraft.network.chat.Style'),
    (r'net\.minecraft\.util\.EnumChatFormatting', 'net.minecraft.ChatFormatting'),
    (r'net\.minecraft\.util\.StatCollector', 'net.minecraft.locale.Language'),
    (r'net\.minecraft\.util\.StringUtils', 'org.apache.commons.lang3.StringUtils'),
    (r'net\.minecraft\.util\.RegistrySimple', 'com.fiskmods.heroes.common.registry.SimpleRegistryBase'),
    (r'net\.minecraft\.util\.ObjectIntIdentityMap', 'com.fiskmods.heroes.common.registry.IntIdentityMap'),
    (r'net\.minecraft\.util\.ITickable', 'net.minecraft.world.Tickable'),
    (r'net\.minecraft\.util\.', 'net.minecraft.util.'),
    (r'net\.minecraft\.block\.Block\b', 'net.minecraft.world.level.block.Block'),
    (r'net\.minecraft\.block\.material\.Material', 'net.minecraft.world.level.material.Material'),
    (r'net\.minecraft\.block\.material\.', 'net.minecraft.world.level.material.'),
    (r'net\.minecraft\.block\.', 'net.minecraft.world.level.block.'),
    (r'net\.minecraft\.init\.Blocks', 'net.minecraft.world.level.block.Blocks'),
    (r'net\.minecraft\.init\.Items', 'net.minecraft.world.item.Items'),
    (r'net\.minecraft\.init\.Potion', 'net.minecraft.world.effect.MobEffects'),
    (r'net\.minecraft\.init\.Enchantments', 'net.minecraft.world.item.enchantment.Enchantments'),
    (r'net\.minecraft\.init\.', 'net.minecraft.core.registries.BuiltInRegistries'),
    (r'net\.minecraft\.item\.ItemBlock', 'net.minecraft.world.item.BlockItem'),
    (r'net\.minecraft\.item\.ItemStack', 'net.minecraft.world.item.ItemStack'),
    (r'net\.minecraft\.item\.Item\b', 'net.minecraft.world.item.Item'),
    (r'net\.minecraft\.item\.', 'net.minecraft.world.item.'),
    (r'net\.minecraft\.creativetab\.CreativeTabs', 'net.minecraft.world.item.CreativeModeTab'),
    (r'net\.minecraft\.creativetab\.', 'net.minecraft.world.item.'),
    (r'net\.minecraft\.nbt\.NBTTagCompound', 'net.minecraft.nbt.CompoundTag'),
    (r'net\.minecraft\.nbt\.NBTTagList', 'net.minecraft.nbt.ListTag'),
    (r'net\.minecraft\.nbt\.NBTTagString', 'net.minecraft.nbt.StringTag'),
    (r'net\.minecraft\.nbt\.NBTTagInt\b', 'net.minecraft.nbt.IntTag'),
    (r'net\.minecraft\.nbt\.NBTTagDouble', 'net.minecraft.nbt.DoubleTag'),
    (r'net\.minecraft\.nbt\.NBTTagFloat', 'net.minecraft.nbt.FloatTag'),
    (r'net\.minecraft\.nbt\.NBTTagByte\b', 'net.minecraft.nbt.ByteTag'),
    (r'net\.minecraft\.nbt\.NBTTagShort', 'net.minecraft.nbt.ShortTag'),
    (r'net\.minecraft\.nbt\.NBTTagLong', 'net.minecraft.nbt.LongTag'),
    (r'net\.minecraft\.nbt\.NBTTagIntArray', 'net.minecraft.nbt.IntArrayTag'),
    (r'net\.minecraft\.nbt\.NBTTagByteArray', 'net.minecraft.nbt.ByteArrayTag'),
    (r'net\.minecraft\.nbt\.NBTBase\.NBTPrimitive', 'net.minecraft.nbt.NumericTag'),
    (r'net\.minecraft\.nbt\.NBTBase', 'net.minecraft.nbt.Tag'),
    (r'net\.minecraft\.nbt\.NBTException', 'net.minecraft.nbt.NbtIo'),
    (r'net\.minecraft\.nbt\.', 'net.minecraft.nbt.'),
    (r'net\.minecraft\.network\.PacketBuffer', 'net.minecraft.network.FriendlyByteBuf'),
    (r'net\.minecraft\.network\.play\.server\.', 'net.minecraft.network.protocol.game.'),
    (r'net\.minecraft\.network\.play\.client\.', 'net.minecraft.network.protocol.game.'),
    (r'net\.minecraft\.network\.', 'net.minecraft.network.'),
    (r'net\.minecraft\.potion\.PotionEffect', 'net.minecraft.world.effect.MobEffectInstance'),
    (r'net\.minecraft\.potion\.Potion\b', 'net.minecraft.world.effect.MobEffect'),
    (r'net\.minecraft\.potion\.', 'net.minecraft.world.effect.'),
    (r'net\.minecraft\.tileentity\.', 'net.minecraft.world.level.block.entity.'),
    (r'net\.minecraft\.inventory\.ContainerPlayer', 'net.minecraft.world.inventory.InventoryMenu'),
    (r'net\.minecraft\.inventory\.Container\b', 'net.minecraft.world.inventory.AbstractContainerMenu'),
    (r'net\.minecraft\.inventory\.InventoryBasic', 'net.minecraft.world.SimpleContainer'),
    (r'net\.minecraft\.inventory\.IInventory', 'net.minecraft.world.Container'),
    (r'net\.minecraft\.inventory\.', 'net.minecraft.world.inventory.'),
    (r'net\.minecraft\.enchantment\.EnumEnchantmentType', 'net.minecraft.world.item.enchantment.EnchantmentCategory'),
    (r'net\.minecraft\.enchantment\.', 'net.minecraft.world.item.enchantment.'),
    (r'net\.minecraft\.stats\.', 'net.minecraft.stats.'),
    (r'net\.minecraft\.scoreboard\.', 'net.minecraft.world.scores.'),
    (r'net\.minecraft\.command\.', 'net.minecraft.commands.'),
    (r'net\.minecraft\.server\.MinecraftServer', 'net.minecraft.server.MinecraftServer'),
    (r'net\.minecraft\.server\.management\.', 'net.minecraft.server.players.'),
    (r'net\.minecraft\.server\.', 'net.minecraft.server.'),
    (r'net\.minecraft\.client\.Minecraft', 'net.minecraft.client.Minecraft'),
    (r'net\.minecraft\.client\.entity\.', 'net.minecraft.client.'),
    (r'net\.minecraft\.client\.gui\.', 'net.minecraft.client.gui.'),
    (r'net\.minecraft\.client\.renderer\.', 'net.minecraft.client.renderer.'),
    (r'net\.minecraft\.client\.model\.', 'net.minecraft.client.model.'),
    (r'net\.minecraft\.client\.audio\.', 'net.minecraft.client.sounds.'),
    (r'net\.minecraft\.client\.settings\.KeyBinding', 'net.minecraft.client.KeyMapping'),
    (r'net\.minecraft\.client\.settings\.GameSettings', 'net.minecraft.client.Options'),
    (r'net\.minecraft\.client\.settings\.', 'net.minecraft.client.Options'),
    (r'net\.minecraft\.client\.resources\.', 'net.minecraft.server.packs.resources.'),
    (r'net\.minecraft\.client\.multiplayer\.', 'net.minecraft.client.multiplayer.'),
    (r'net\.minecraft\.client\.network\.', 'net.minecraft.client.multiplayer.'),
    (r'net\.minecraft\.client\.particle\.', 'net.minecraft.client.particle.'),
    (r'net\.minecraft\.client\.OpenGlHelper', 'com.mojang.blaze3d.platform.GlStateManager'),
    (r'net\.minecraft\.client\.', 'net.minecraft.client.'),
    # fml/forge
    (r'cpw\.mods\.fml\.relauncher\.SideOnly', 'net.minecraftforge.api.distmarker.OnlyIn'),
    (r'cpw\.mods\.fml\.relauncher\.Side', 'com.fiskmods.heroes.common.network.Side'),
    (r'cpw\.mods\.fml\.common\.network\.ByteBufUtils', 'com.fiskmods.heroes.common.network.ByteBufUtils'),
    (r'cpw\.mods\.fml\.common\.Mod\b', 'net.minecraftforge.fml.common.Mod'),
    (r'cpw\.mods\.fml\.common\.eventhandler\.SubscribeEvent', 'net.minecraftforge.eventbus.api.SubscribeEvent'),
    (r'cpw\.mods\.fml\.common\.gameevent\.', 'net.minecraftforge.event.'),
    (r'cpw\.mods\.fml\.common\.network\.simpleimpl\.IMessage\b', 'com.fiskmods.heroes.common.network.IMessage'),
    (r'cpw\.mods\.fml\.common\.network\.simpleimpl\.IMessageHandler', 'com.fiskmods.heroes.common.network.IMessageHandler'),
    (r'cpw\.mods\.fml\.common\.network\.simpleimpl\.MessageContext', 'com.fiskmods.heroes.common.network.MessageContext'),
    (r'cpw\.mods\.fml\.common\.network\.NetworkRegistry\.TargetPoint', 'com.fiskmods.heroes.common.network.TargetPoint'),
    (r'cpw\.mods\.fml\.common\.network\.', 'net.minecraftforge.network.'),
    (r'cpw\.mods\.fml\.common\.registry\.GameRegistry', 'net.minecraftforge.registries.GameData'),
    (r'cpw\.mods\.fml\.common\.registry\.', 'net.minecraftforge.registries.'),
    (r'cpw\.mods\.fml\.common\.event\.', 'net.minecraftforge.fml.event.'),
    (r'cpw\.mods\.fml\.common\.Loader', 'net.minecraftforge.fml.ModList'),
    (r'cpw\.mods\.fml\.common\.', 'net.minecraftforge.fml.common.'),
    (r'cpw\.mods\.fml\.relauncher\.', 'net.minecraftforge.fml.loading.'),
    (r'cpw\.mods\.fml\.', 'net.minecraftforge.fml.'),
    (r'net\.minecraftforge\.common\.MinecraftForge', 'net.minecraftforge.common.MinecraftForge'),
    (r'net\.minecraftforge\.event\.terraingen\.', 'net.minecraftforge.event.level.'),
    (r'net\.minecraftforge\.event\.entity\.', 'net.minecraftforge.event.entity.'),
    (r'net\.minecraftforge\.event\.', 'net.minecraftforge.event.'),
    (r'net\.minecraftforge\.common\.config\.Configuration', 'com.fiskmods.heroes.common.config.Configuration'),
    (r'net\.minecraftforge\.common\.config\.Property', 'com.fiskmods.heroes.common.config.Property'),
    (r'net\.minecraftforge\.common\.util\.EnumHelper', 'net.minecraftforge.common.util.EnumHelper'),
    (r'net\.minecraftforge\.common\.ForgeChunkManager', 'net.minecraftforge.common.world.ForgeChunkManager'),
    (r'net\.minecraftforge\.common\.', 'net.minecraftforge.common.'),
    (r'net\.minecraftforge\.client\.IItemRenderer', 'net.minecraftforge.client.extensions.common.IClientItemExtensions'),
    (r'net\.minecraftforge\.client\.', 'net.minecraftforge.client.'),
    (r'net\.minecraftforge\.event\.ServerChatEvent', 'net.minecraftforge.event.ServerChatEvent'),
    (r'net\.minecraftforge\.oredict\.', 'net.minecraftforge.registries.'),
    (r'net\.minecraftforge\.', 'net.minecraftforge.'),
    (r'net\.minecraft\.launchwrapper\.', 'net.minecraftforge.fml.loading.'),
]

# ---------- 4. Metodos/campos MCP 1.7.10 -> MojMap 1.20.1 (curada, cresce) ----------
MEMBER_RENAMES = {
    # extended properties (Forge 1.7.10) -> ExtendedEntityProps (proprio) — ver translate_file
    'getMinecraftServerInstance': 'getMinecraftServer',
    'getEffectiveSide': 'getEffectiveSide',


    # Entity
    'posX': None, 'posY': None, 'posZ': None,  # tratados por contexto depois
    'worldObj': 'level',
    'rotationPitch': 'xRot',
    'rotationYaw': 'yRot',
    'prevRotationPitch': 'xRotO',
    'prevRotationYaw': 'yRotO',
    'prevPosX': 'xo', 'prevPosY': 'yo', 'prevPosZ': 'zo',
    'motionX': None, 'motionY': None, 'motionZ': None,  # getDeltaMovement()
    'onGround': 'onGround',
    'isDead': None,  # removed
    'width': None, 'height': None,
    'getDistanceSqToEntity': 'distanceToSqr',
    'getDistanceSq': 'distanceToSqr',
    'getDistance': 'distanceTo',
    'setPositionAndUpdate': 'teleportTo',
    'setLocationAndAngles': 'moveTo',
    'setPosition': 'setPos',
    'getPositionVector': 'position',
    'getLookVec': 'getLookAngle',
    'getLook': 'getViewVector',
    'getEyeHeight': 'getEyeHeight',
    'getHorizontalFacing': 'getDirection',
    'getEntityId': 'getId',
    'setDead': 'discard',
    'onEntityUpdate': 'baseTick',
    'moveEntity': 'move',
    'addVelocity': 'push',
    'isEntityAlive': 'isAlive',
    'getHeldItem': 'getMainHandItem',
    'getEquipmentInSlot': 'getItemBySlot',
    'setCurrentItemOrArmor': 'setItemSlot',
    'getInventory': 'getInventory',
    'canBeCollidedWith': 'canBeCollidedWith',
    'getBoundingBox': 'getBoundingBox',
    'setSize': 'refreshDimensions',
    'riddenByEntity': None, 'ridingEntity': None,
    'isSneaking': 'isShiftKeyDown',
    'setSneaking': 'setShiftKeyDown',
    'isSprinting': 'isSprinting',
    'setSprinting': 'setSprinting',
    'getName': 'getName',
    'setCustomNameTag': 'setCustomName',
    'getCustomNameTag': 'getName',  # aprox
    'hasCustomNameTag': 'hasCustomName',
    'shouldRenderInPass': None,
    'getShadowSize': None,
    'execute': None,
    # LivingEntity
    'getHealth': 'getHealth',
    'setHealth': 'setHealth',
    'getMaxHealth': 'getMaxHealth',
    'getAITick': None,
    'getHeldItemMainhand': 'getMainHandItem',
    'getHeldItemOffhand': 'getOffhandItem',
    'getTotalArmorValue': 'getArmorValue',
    'getLastAttacker': 'getLastHurtByMob',
    'getAttackTarget': 'getTarget',
    'setAttackTarget': 'setTarget',
    'getNavigator': 'getNavigation',
    'getEntityAttribute': 'getAttribute',
    'getAttributeMap': 'getAttributes',
    'setRevengeTarget': 'setLastHurtByMob',
    'canBreatheHere': None,
    'isChild': 'isBaby',
    'onLivingUpdate': 'aiStep',
    'getIdleTime': None,
    'jumpMovementFactor': 'speed',
    'moveStrafing': 'xxa', 'moveForward': 'zza', 'moveVertical': 'yya',
    'randomYawVelocity': None,
    'newPosRotationIncrements': None,
    # Player
    'inventory': 'getInventory()',  # campo -> metodo (tratamento especial)
    'getCurrentEquippedItem': 'getMainHandItem',
    'isUsingItem': 'isUsingItem',
    'getItemInUse': 'getUseItem',
    'getItemInUseDuration': 'getUseItemRemainingTicks',
    'clearItemInUse': 'stopUsingItem',
    'getFoodStats': 'getFoodData',
    'canPlayerEdit': 'mayBuild',
    'isPlayerSleeping': 'isSleeping',
    'getSleepTimer': 'getSleepTimer',
    'wakeUpPlayer': 'stopSleeping',
    'closeScreen': 'closeContainer',
    'openGui': None,
    'getXPPoints': 'experienceLevel',
    'addExperience': 'giveExperiencePoints',
    'capabilites': 'getAbilities',
    'capabilities': 'getAbilities',
    'getPlayerCoordinates': 'blockPosition',
    # World/Level
    'isRemote': 'isClientSide',
    'getBlock': 'getBlockState',   # aproximado
    'setBlock': 'setBlock',
    'setBlockToAir': 'removeBlock',
    'getBlockMetadata': None,
    'getBlockPowerInput': None,
    'isAirBlock': 'isEmptyBlock',
    'getTileEntity': 'getBlockEntity',
    'setTileEntity': 'setBlockEntity',
    'removeTileEntity': 'removeBlockEntity',
    'getEntitiesWithinAABB': 'getEntitiesOfClass',
    'getEntitiesWithinAABBExcludingEntity': 'getEntities',
    'getEntitiesInAABBexcluding': 'getEntities',
    'getClosestPlayerToEntity': 'getNearestPlayer',
    'getClosestPlayer': 'getNearestPlayer',
    'getPlayerEntityByName': 'getPlayerByName',
    'getPlayerEntityByUUID': 'getPlayerByUUID',
    'getAllEntities': 'getEntities',  # aprox
    'spawnEntityInWorld': 'addFreshEntity',
    'createExplosion': 'explode',
    'getWorldTime': 'getDayTime',
    'getSeed': 'getSeed',
    'getTopBlock': 'getHeightmapPos',
    'getHeightValue': 'getHeight',
    'getBiomeGenForCoords': 'getBiome',
    'canBlockSeeTheSky': 'canSeeSky',
    'isDaytime': 'isDay',
    'getCurrentDate': None,
    'playSoundEffect': 'playSound',  # assinatura mudou
    'playSoundAtEntity': 'playSound',
    'playSoundToNearExcept': 'playSound',
    'getTotalWorldTime': 'getGameTime',
    'getScoreboard': 'getScoreboard',
    'getGameRules': 'getGameRules',
    'getWorldInfo': 'getLevelData',
    'getChunkFromBlockCoords': 'getChunkAt',
    'getChunkFromChunkCoords': 'getChunk',
    'blockExists': 'hasChunkAt',
    'doPreChunk': None,
    'getCollidingBoundingBoxes': 'getCollisions',  # aprox
    'rayTraceBlocks': None,  # nosso Raytrace cobre
    'getLightBrightnessForSkyBlocks': 'getBrightness',
    'isBlockIndirectlyGettingPowered': 'hasNeighborSignal',
    'getStrongestIndirectPower': 'getBestNeighborSignal',
    'getRedstonePowerFromNeighbors': 'getBestNeighborSignal',
    'scheduleBlockUpdate': 'scheduleTick',
    'notifyBlocksOfNeighborChange': 'updateNeighborsAt',
    'markBlockForUpdate': 'sendBlockUpdated',
    'markBlockRangeForRenderUpdate': 'setBlocksDirty',
    'playAuxSFX': 'levelEvent',
    'playBroadcastSound': 'globalLevelEvent',
    'newExplosion': 'explode',
    # Block
    'getMaterial': 'defaultBlockState',  # aproximado
    'isNormalCube': 'isRedstoneConductor',
    'isFullCube': 'isCollisionShapeFullBlock',
    'isOpaqueCube': 'canOcclude',
    'renderAsNormalBlock': None,
    'getRenderType': 'getRenderShape',
    'getCollisionBoundingBoxFromPool': 'getCollisionShape',
    'setBlockBoundsBasedOnState': None,
    'setBlockBounds': None,
    'addCollisionBoxesToList': None,
    'onBlockActivated': 'use',
    'onBlockClicked': 'attack',
    'onEntityCollidedWithBlock': 'entityInside',
    'onEntityWalking': 'stepOn',
    'onBlockHarvested': None,
    'breakBlock': 'onRemove',
    'onBlockAdded': 'onPlace',
    'onNeighborBlockChange': 'neighborChanged',
    'canPlaceBlockAt': 'canSurvive',  # aprox
    'canBlockStay': 'canSurvive',
    'getItemDropped': 'getCloneItemStack',  # aprox
    'quantityDropped': None,
    'damageDropped': None,
    'getBlocksMovement': None,
    'isReplaceable': 'canBeReplaced',
    'getRenderBlockPass': None,
    'shouldSideBeRendered': 'skipRendering',  # aprox
    'getSelectedBoundingBoxFromPool': 'getShape',
    'collisionRayTrace': 'clip',
    'harvestBlock': 'playerWillDestroy',
    'getPlayerRelativeBlockHardness': 'getDestroyProgress',
    'removedByPlayer': 'onDestroyedByPlayer',
    'getExplosionResistance': 'getExplosionResistance',
    'dropBlockAsItemWithChance': 'dropResources',
    'dropBlockAsItem': 'destroy',
    'getBlockHardness': 'defaultDestroyTime',
    'tickRate': 'getTickSpeed',  # aprox
    'updateTick': 'tick',
    'randomDisplayTick': 'animateTick',
    # ItemStack / Item
    'getDisplayName': 'getHoverName',
    'hasDisplayName': 'hasCustomHoverName',
    'getUnlocalizedName': 'getDescriptionId',
    'getItem': 'getItem',
    'stackSize': 'getCount',  # campo!
    'getMaxStackSize': 'getMaxStackSize',
    'getItemDamage': 'getDamageValue',
    'setItemDamage': 'setDamageValue',
    'getMaxDamage': 'getMaxDamage',
    'isItemDamaged': 'isDamaged',
    'hasEffect': 'hasFoil',
    'getTooltip': 'getTooltipLines',
    'getItemEnchantability': 'getEnchantmentValue',
    'isItemEnchanted': 'isEnchanted',
    'addEnchantment': 'enchant',
    'isStackable': 'isStackable',
    'copy': 'copy',
    'writeToNBT': 'save',
    'readFromNBT': None,  # ItemStack.of
    # NBT
    'setInteger': 'putInt',
    'setString': 'putString',
    'setBoolean': 'putBoolean',
    'setFloat': 'putFloat',
    'setDouble': 'putDouble',
    'setShort': 'putShort',
    'setLong': 'putLong',
    'setByte': 'putByte',
    'setTag': 'put',
    'setIntArray': 'putIntArray',
    'setByteArray': 'putByteArray',
    'getInteger': 'getInt',
    'getString': 'getString',
    'getBoolean': 'getBoolean',
    'getFloat': 'getFloat',
    'getDouble': 'getDouble',
    'getShort': 'getShort',
    'getLong': 'getLong',
    'getByte': 'getByte',
    'getCompoundTag': 'getCompound',
    'getTag': 'get',
    'hasKey': 'contains',
    'hasKey_1': None,
    'getKeySet': 'getAllKeys',
    'getTagList': 'getList',
    'appendTag': 'add',
    'tagCount': 'size',
    # Vec3
    'xCoord': 'x', 'yCoord': 'y', 'zCoord': 'z',
    'distanceTo': 'distanceTo',
    'squareDistanceTo': 'distanceToSqr',
    'lengthVector': 'length',
    'normalize': 'normalize',
    'dotProduct': 'dot',
    'crossProduct': 'cross',
    'subtractReverse': None,
    'rotateAroundX': 'xRot',
    'rotateAroundY': 'yRot',
    # MathHelper
    'clamp_float': 'clamp',
    'clamp_int': 'clamp',
    'sin': 'sin', 'cos': 'cos', 'sqrt_float': 'sqrt',
    'floor_double': 'floor', 'floor_float': 'floor',
    'ceiling_double_int': 'ceil', 'ceiling_float_int': 'ceil',
    'abs': 'abs',
    'wrapAngleTo180_float': 'wrapDegrees',
    'wrapAngleTo180_double': 'wrapDegrees',
    'truncateDoubleToInt': None,
    'randomFloatClamp': None,
    # ResourceLocation
    'getResourceDomain': 'getNamespace',
    'getResourcePath': 'getPath',
    # potion
    'getId': None,
    'isReady': 'isDurationEffectTick',
    'performEffect': 'applyEffectTick',
    'affectEntity': 'applyInstantenousEffect',
    # various
    'getCommandSenderName': 'getName',
    'canCommandSenderUseCommand': 'hasPermission',
    'addChatMessage': 'sendSystemMessage',
    'translateToLocal': None,
    'getCurrentLanguage': None,
    'doesGuiPauseGame': 'isPauseScreen',
    'updateScreen': 'tick',
    'drawScreen': 'render',
    'initGui': 'init',
    'mouseClicked': 'mouseClicked',
    'keyTyped': 'keyPressed',
    'actionPerformed': None,
    'onGuiClosed': 'removed',
    'handleMouseInput': None,
    'drawDefaultBackground': 'renderBackground',
    'drawCenteredString': 'drawCenteredString',
    'drawString': 'drawString',
    'drawRect': 'fill',
    'drawGradientRect': 'renderGradientBackground',
    'mc': None,
    'fontRendererObj': 'font',
    'width': 'width', 'height': 'height',
    # player capabilities (field_71075_bZ)
    'isCreativeMode': 'instabuild',
    'allowFlying': 'mayfly',
    'isFlying': 'flying',
    'disableDamage': 'invulnerable',
    'allowEdit': 'mayBuild',
    'getCurrentItem': 'getMainHandItem',
    # entidades comuns
    'writeEntityToNBT': 'addAdditionalSaveData',
    'readEntityFromNBT': 'readAdditionalSaveData',
    'entityInit': 'defineSynchedData',
    'onUpdate': 'tick',
    'onDeathUpdate': 'tickDeath',
    'setBeenAttacked': None,
    'attackEntityFrom': 'hurt',
    'damageEntity': 'actuallyHurt',
    'isEntityInvulnerable': 'isInvulnerableTo',
    'getTotalArmorValue': 'getArmorValue',
    'heal': 'heal',
    'getMaxHealth': 'getMaxHealth',
}

SRG_RE = re.compile(r'\b(field|func|p)_(\d+)_([A-Za-z0-9_]*)\b')

def translate_code(src, srg_tab):
    # tokenizador simples: protege strings e comentarios
    out = []
    i = 0
    n = len(src)
    while i < n:
        c = src[i]
        if c == '"':
            j = i + 1
            while j < n:
                if src[j] == '\\': j += 2; continue
                if src[j] == '"': break
                j += 1
            out.append(src[i:j+1]); i = j + 1
        elif c == "'":
            j = i + 1
            while j < n:
                if src[j] == '\\': j += 2; continue
                if src[j] == "'": break
                j += 1
            out.append(src[i:j+1]); i = j + 1
        elif c == '/' and i+1 < n and src[i+1] == '/':
            j = src.find('\n', i)
            if j == -1: j = n
            out.append(src[i:j]); i = j
        elif c == '/' and i+1 < n and src[i+1] == '*':
            j = src.find('*/', i)
            if j == -1:
                j = n
            else:
                j += 2
            out.append(src[i:j]); i = j
        else:
            # trecho de codigo: ate proximo especial
            j = i
            while j < n and src[j] not in '"\'/':
                j += 1
            if j == i:
                out.append(c); i += 1
            else:
                out.append(src[i:j]); i = j
    code = ''.join(out)
    # NOTA: acima o texto ja esta com strings/comments preservados; aplicar renomes
    # apenas nos trechos de codigo — reprocessar por tokens
    return code

def aplica_pacotes(txt):
    """Uma passada com placeholders: regras nao reaplicam no texto ja reescrito."""
    placeholders = {}
    for pat, rep in PACKAGE_RENAMES:
        def _sub(m, rep=rep):
            key = f"\x00PH{len(placeholders)}\x00"
            placeholders[key] = rep
            return key
        txt = re.sub(pat, _sub, txt)
    for key, val in placeholders.items():
        txt = txt.replace(key, val)
    return txt

def apply_segment(code, srg_tab):
    linhas = code.split('\n')
    out = []
    buf = []
    for ln in linhas:
        if ln.strip().startswith('import '):
            if buf:
                out.append(('code', '\n'.join(buf)))
                buf = []
            out.append(('import', ln))
        else:
            buf.append(ln)
    if buf:
        out.append(('code', '\n'.join(buf)))
    partes = []
    for tipo, txt in out:
        if tipo == 'import':
            txt = aplica_pacotes(txt)
            # imports de Minecraft/Forge: renome de classe simples tambem vale
            if 'com.fiskmods' not in txt:
                def cls_sub(m):
                    w = m.group(0)
                    return CLASS_RENAMES.get(w, w)
                cls_pat = re.compile(r'\b(' + '|'.join(re.escape(k) for k in CLASS_RENAMES if CLASS_RENAMES[k]) + r')\b')
                txt = cls_pat.sub(cls_sub, txt)
            partes.append(txt)
        else:
            partes.append(apply_code(txt, srg_tab))
    return '\n'.join(partes)

def apply_code(code, srg_tab):
    def srg_sub(m):
        whole = m.group(0)
        if whole in srg_tab:
            return srg_tab[whole]
        return whole
    code = SRG_RE.sub(srg_sub, code)
    # 2. pacotes (uma passada com placeholders)
    code = aplica_pacotes(code)
    # 3. classes simples
    def cls_sub(m):
        w = m.group(0)
        return CLASS_RENAMES.get(w, w)
    cls_pat = re.compile(r'\b(' + '|'.join(re.escape(k) for k in CLASS_RENAMES if CLASS_RENAMES[k]) + r')\b')
    code = cls_pat.sub(cls_sub, code)
    # 4. extended properties (metodos do Forge 1.7.10 em Entity) -> ExtendedEntityProps
    code = re.sub(r'([\w.()]+?)\.getExtendedProperties\(', r'com.fiskmods.heroes.common.compat.ExtendedEntityProps.get(\1, ', code)
    code = re.sub(r'([\w.()]+?)\.registerExtendedProperties\(', r'com.fiskmods.heroes.common.compat.ExtendedEntityProps.register(\1, ', code)
    code = re.sub(r'([\w.()]+?)\.removeExtendedProperties\(', r'com.fiskmods.heroes.common.compat.ExtendedEntityProps.remove(\1, ', code)
    return code

def translate_file(src, srg_tab):
    saida = []
    i = 0
    n = len(src)
    while i < n:
        c = src[i]
        if c == '"':
            j = i + 1
            while j < n:
                if src[j] == '\\': j += 2; continue
                if src[j] == '"': break
                j += 1
            saida.append(src[i:j+1]); i = j + 1
        elif c == "'":
            j = i + 1
            while j < n:
                if src[j] == '\\': j += 2; continue
                if src[j] == "'": break
                j += 1
            saida.append(src[i:j+1]); i = j + 1
        elif c == '/' and i+1 < n and src[i+1] == '/':
            j = src.find('\n', i)
            if j == -1: j = n
            saida.append(src[i:j]); i = j
        elif c == '/' and i+1 < n and src[i+1] == '*':
            j = src.find('*/', i)
            if j == -1:
                j = n
            else:
                j += 2
            saida.append(src[i:j]); i = j
        else:
            j = i
            while j < n and src[j] not in '"\'/':
                j += 1
            if j == i:
                saida.append(c); i += 1
            else:
                saida.append(apply_segment(src[i:j], srg_tab)); i = j
    return ''.join(saida)

def main():
    srg_tab = load_srg()
    print(f"SRG carregado: {len(srg_tab)} nomes")
    count = 0
    skipped = 0
    for root, dirs, files in os.walk(SRC):
        for f in files:
            if not f.endswith('.java'): continue
            srcp = os.path.join(root, f)
            rel = os.path.relpath(srcp, SRC)
            dstp = os.path.join(DST, rel)
            if os.path.exists(dstp):
                skipped += 1
                continue  # ja portado a mao — nao tocar
            os.makedirs(os.path.dirname(dstp), exist_ok=True)
            src = open(srcp, encoding='utf-8', errors='replace').read()
            out = translate_file(src, srg_tab)
            open(dstp, 'w', encoding='utf-8').write(out)
            count += 1
    print(f"traduzidos: {count} | ja existentes (mantidos): {skipped}")

if __name__ == '__main__':
    main()
