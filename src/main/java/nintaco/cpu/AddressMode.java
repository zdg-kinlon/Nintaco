package nintaco.cpu;

import nintaco.shared.IntToIntFunction;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import static nintaco.util.ByteUtil.getU16High;
import static nintaco.util.ByteUtil.toI8;
import static nintaco.util.ByteUtil.toU16;
import static nintaco.util.ByteUtil.toU8;

public class AddressMode {

    private final CPU cpu;
    private final Register reg;
    private final Interrupt interrupt;
    private final State state;

    public AddressMode(CPU cpu) {
        this.cpu = cpu;
        this.reg = cpu.register();
        this.interrupt = cpu.interrupt();
        this.state = cpu.state();
    }

    public static boolean checkPageCrosseds(int addr, int offset) {
        return getU16High(addr) != getU16High(toU16(addr + offset));
    }

    public static int offsetInPage(int addr, int offset) {
        return toU16(getU16High(addr), addr + offset);
    }

    public void absolute_read(IntConsumer inst) {
        int address = cpu.read_u16_pc();
        address = cpu.read_u8(address);
        inst.accept(address);
    }

    public void absolute_modify(IntToIntFunction inst) {
        int address = cpu.read_u16_pc();
        int value = cpu.read_u8(address);
        cpu.write_u8(address, value);
        value = inst.apply(value);
        cpu.write_u8(address, value);
    }

    public void absolute_write(IntConsumer inst) {
        int address = cpu.read_u16_pc();
        inst.accept(address);
    }

    private void absolute_read(IntConsumer inst, int offset) {
        int address = cpu.read_u16_pc();
        int value = toU16(address + offset);
        if (checkPageCrosseds(address, offset)) {
            cpu.read_u8(value);
        }
        value = cpu.read_u8(value);
        inst.accept(value);
    }

    public void absolute_x_read(IntConsumer inst) {
        absolute_read(inst, reg.x());
    }

    public void absolute_y_read(IntConsumer inst) {
        absolute_read(inst, reg.y());
    }

    private void absolute_modify(IntToIntFunction inst, int offset) {
        int address = cpu.read_u16_pc();
        int value = offsetInPage(address, offset);
        cpu.read_u8(value);
        address = toU16(address + offset);
        value = cpu.read_u8(address);
        cpu.write_u8(address, value);
        value = inst.apply(value);
        cpu.write_u8(address, value);
    }

    public void absolute_x_modify(IntToIntFunction inst) {
        absolute_modify(inst, reg.x());
    }

    public void absolute_y_modify(IntToIntFunction inst) {
        absolute_modify(inst, reg.y());
    }

    private void absolute_write(IntConsumer inst, int offset) {
        int address = cpu.read_u16_pc();
        int value = toU16(address + offset);
        cpu.read_u8(offsetInPage(address, offset));
        inst.accept(value);
    }

    public void absolute_x_write(IntConsumer inst) {
        absolute_write(inst, reg.x());
    }

    public void absolute_y_write(IntConsumer inst) {
        absolute_write(inst, reg.y());
    }

    public void zero_page_read(IntConsumer inst) {
        int address = cpu.read_u8_pc();
        address = cpu.read_u8(address);
        inst.accept(address);
    }

    public void zero_page_modify(IntToIntFunction inst) {
        int address = cpu.read_u8_pc();
        int value = cpu.read_u8(address);
        cpu.write_u8(address, value);
        value = inst.apply(value);
        cpu.write_u8(address, value);
    }

    public void zero_page_write(IntConsumer inst) {
        int address = cpu.read_u8_pc();
        inst.accept(address);
    }

    private void zero_page_read(IntConsumer inst, int offset) {
        int address = cpu.read_u8_pc();
        cpu.read_u8(address);
        inst.accept(cpu.read_u8(toU8(address + offset)));
    }

    public void zero_page_x_read(IntConsumer inst) {
        zero_page_read(inst, reg.x());
    }

    public void zero_page_y_read(IntConsumer inst) {
        zero_page_read(inst, reg.y());
    }

    public void zero_page_x_modify(IntToIntFunction inst) {
        int address = cpu.read_u8_pc();
        cpu.read_u8(address);
        address = toU8(address + reg.x());
        int value = cpu.read_u8(address);
        cpu.write_u8(address, value);
        value = inst.apply(value);
        cpu.write_u8(address, value);
    }

    private void zero_page_write(IntConsumer inst, int offset) {
        int address = cpu.read_u8_pc();
        cpu.read_u8(address);
        address = toU8(address + offset);
        inst.accept(address);
    }

    public void zero_page_x_write(IntConsumer inst) {
        zero_page_write(inst, reg.x());
    }

    public void zero_page_y_write(IntConsumer inst) {
        zero_page_write(inst, reg.y());
    }

    public void indirect_jmp(IntConsumer inst) {
        int address = cpu.read_u16_pc();
        address = cpu.read_u16_bug(address);
        inst.accept(address);
    }

    public void indirect_x_read(IntConsumer inst) {
        int address = cpu.read_u8_pc();
        cpu.read_u8(address);
        address = toU8(address + reg.x());
        address = cpu.read_u16_bug(address);
        address = cpu.read_u8(address);
        inst.accept(address);
    }

    public void indirect_x_modify(IntToIntFunction inst) {
        int value = cpu.read_u8_pc();
        cpu.read_u8(value);
        int address = toU8(value + reg.x());
        address = cpu.read_u16_bug(address);
        value = cpu.read_u8(address);
        cpu.write_u8(address, value);
        value = inst.apply(value);
        cpu.write_u8(address, value);
    }

    public void indirect_x_write(IntConsumer inst) {
        int address = cpu.read_u8_pc();
        cpu.read_u8(address);
        address = toU8(address + reg.x());
        address = cpu.read_u16_bug(address);
        inst.accept(address);
    }

    public void indirect_y_read(IntConsumer inst) {
        int address = cpu.read_u8_pc();
        address = cpu.read_u16_bug(address);
        int value = address + reg.y();
        if (checkPageCrosseds(address, reg.y())) {
            cpu.read_u8(value);
        }
        value = cpu.read_u8(value);
        inst.accept(value);
    }

    public void indirect_y_modify(IntToIntFunction inst) {
        int address = cpu.read_u8_pc();
        int value = cpu.read_u16_bug(address);
        address = offsetInPage(value, reg.y());
        cpu.read_u8(address);
        address = toU16(value + reg.y());
        value = cpu.read_u8(address);
        cpu.write_u8(address, value);
        value = inst.apply(value);
        cpu.write_u8(address, value);
    }

    public void indirect_y_write(IntConsumer inst) {
        int address = cpu.read_u8_pc();
        int value = cpu.read_u16_bug(address);
        cpu.read_u8(offsetInPage(value, reg.y()));
        value = toU16(value + reg.y());
        inst.accept(value);
    }

    public void immediate(IntConsumer inst) {
        int address = cpu.read_u8_pc();
        inst.accept(address);
    }

    public void implied_accumulator(IntToIntFunction inst) {
        cpu.read_u8(reg.pc());
        reg.a(inst.apply(reg.a()));
    }

    public void implied(Runnable inst) {
        cpu.read_u8(reg.pc());
        inst.run();
    }

    public void relative(BooleanSupplier inst) {
        int offset = toI8(cpu.read_u8_pc());
        boolean branchTaken = inst.getAsBoolean();
        if (branchTaken) {
            boolean clearNMI = false;
            boolean clearIRQ = false;
            if (interrupt.nmiRequested() && !interrupt.triggerNMI()) {
                clearNMI = true;
            }
            if (interrupt.irqRequested() != 0 && !interrupt.triggerIRQ()) {
                clearIRQ = true;
            }
            cpu.read_u8(reg.pc());
            if (clearNMI) {
                interrupt.triggerNMI(false);
            }
            if (clearIRQ) {
                interrupt.triggerIRQ(false);
            }
            int address = toU16(reg.pc() + offset);
            reg.pc((reg.pc() & 0xFF00) | (address & 0x00FF));
            if (checkPageCrossed(reg.pc(), address)) {
                cpu.read_u8(reg.pc());
                reg.pc(address);
            }
        }
    }

    // https://forums.nesdev.org/viewtopic.php?p=297765
    private void _tas_ahx_shx_shy(int indexReg, int valueReg) {
        int bassAddr = cpu.read_u16_pc();

        boolean pageCrossed = checkPageCrosseds(bassAddr, indexReg);
        cpu.read_u8(offsetInPage(bassAddr, indexReg));

        boolean hadDMA = state.hasDmcCycle();

        int address = toU16(bassAddr + indexReg);
        if (pageCrossed) {
            address &= toU16(valueReg, address);
        }
        int value = hadDMA ? valueReg : (valueReg & getU16High(bassAddr + 0x100));
        cpu.write_u8(address, value);
    }

    public void absolute_x_shy(IntSupplier inst) {
        _tas_ahx_shx_shy(reg.x(), inst.getAsInt());
    }

    public void absolute_y_shx(IntSupplier inst) {
        _tas_ahx_shx_shy(reg.y(), inst.getAsInt());
    }

    public boolean checkPageCrossed(int address_old, int address_new) {
        return (address_old & 0xFF00) != (address_new & 0xFF00);
    }
}
