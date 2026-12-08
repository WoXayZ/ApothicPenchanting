var ASMAPI = Java.type('net.neoforged.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');

// Apothic replaces every Enchantment.getMaxLevel() call, including the one in getFullname.
// Penchant's name mixin requires that exact call. Put it back in getFullname only.
function initializeCoreMod() {
    return {
        'restore_fullname_max_level': {
            'target': {
                'type': 'CLASS',
                'name': 'net.minecraft.world.item.enchantment.Enchantment'
            },
            'transformer': function(classNode) {
                var getFullname = ASMAPI.mapMethod('getFullname');
                var getMaxLevel = ASMAPI.mapMethod('getMaxLevel');
                var methods = classNode.methods;
                var restored = 0;
                for (var i = 0; i < methods.size(); i++) {
                    var method = methods.get(i);
                    if (method.name != getFullname) continue;
                    var instr = method.instructions;
                    for (var ix = 0; ix < instr.size(); ix++) {
                        var node = instr.get(ix);
                        if (node.getOpcode() == Opcodes.INVOKESTATIC
                                && node.owner == 'dev/shadowsoffire/apothic_enchanting/asm/EnchHooks'
                                && node.name == 'getMaxLevel'
                                && node.desc == '(Lnet/minecraft/world/item/enchantment/Enchantment;)I') {
                            instr.set(node, new MethodInsnNode(
                                    Opcodes.INVOKEVIRTUAL,
                                    'net/minecraft/world/item/enchantment/Enchantment',
                                    getMaxLevel,
                                    '()I',
                                    false));
                            restored++;
                        }
                    }
                }
                if (restored > 0) {
                    ASMAPI.log('INFO', 'Restored ' + restored + ' getMaxLevel() call(s) in Enchantment.getFullname for Penchant');
                }
                return classNode;
            }
        }
    };
}
