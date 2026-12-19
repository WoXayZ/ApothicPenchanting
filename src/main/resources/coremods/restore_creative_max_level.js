var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var Handle = Java.type('org.objectweb.asm.Handle');
var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');

// Apotheosis replaces Enchantment.getMaxLevel() in CreativeModeTabs, including the lambda handles.
// Penchant's creative-tab mixin requires those exact calls. Put them back after Apotheosis.
function initializeCoreMod() {
    return {
        'restore_creative_max_level': {
            'target': {
                'type': 'CLASS',
                'name': 'net.minecraft.world.item.CreativeModeTabs'
            },
            'transformer': function(classNode) {
                var getMaxLevel = ASMAPI.mapMethod('getMaxLevel');
                var restored = 0;
                var methods = classNode.methods;
                for (var i = 0; i < methods.size(); i++) {
                    var instr = methods.get(i).instructions;
                    for (var ix = 0; ix < instr.size(); ix++) {
                        var node = instr.get(ix);
                        if (node.getOpcode() == Opcodes.INVOKESTATIC
                                && node.owner == 'dev/shadowsoffire/apotheosis/ench/asm/EnchHooks'
                                && node.name == 'getMaxLevel'
                                && node.desc == '(Lnet/minecraft/world/item/enchantment/Enchantment;)I') {
                            instr.set(node, new MethodInsnNode(
                                    Opcodes.INVOKEVIRTUAL,
                                    'net/minecraft/world/item/enchantment/Enchantment',
                                    getMaxLevel,
                                    '()I',
                                    false));
                            restored++;
                        } else if (node.getOpcode() == Opcodes.INVOKEDYNAMIC) {
                            var args = node.bsmArgs;
                            for (var k = 0; k < args.length; k++) {
                                if (args[k] instanceof Handle) {
                                    var handle = args[k];
                                    if (handle.getOwner() == 'dev/shadowsoffire/apotheosis/ench/asm/EnchHooks'
                                            && handle.getName() == 'getMaxLevel'
                                            && handle.getDesc() == '(Lnet/minecraft/world/item/enchantment/Enchantment;)I') {
                                        args[k] = new Handle(
                                                Opcodes.H_INVOKEVIRTUAL,
                                                'net/minecraft/world/item/enchantment/Enchantment',
                                                getMaxLevel,
                                                '()I',
                                                false);
                                        restored++;
                                    }
                                }
                            }
                        }
                    }
                }
                if (restored > 0) {
                    ASMAPI.log('INFO', 'Restored ' + restored + ' getMaxLevel() call(s) in CreativeModeTabs for Penchant');
                }
                return classNode;
            }
        }
    };
}
