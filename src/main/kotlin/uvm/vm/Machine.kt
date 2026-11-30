package uvm.vm

import uvm.model.Command
import uvm.model.Layout
import uvm.model.LoadConstCommand
import uvm.model.LoadMemCommand
import uvm.model.NegCommand
import uvm.model.StoreMemCommand
import uvm.model.UvmException

/**
 * Исполнитель команд УВМ.
 *
 * Интерпретатор читает команды из памяти, переводит их в промежуточное
 * представление и выполняет. Память и стек можно передать снаружи,
 * чтобы повторно использовать их между запусками.
 *
 * @param memory модель памяти.
 * @param operandStack стек операндов.
 */
class Machine(
    val memory: Memory = Memory(),
    val operandStack: OperandStack = OperandStack(),
) {

    /** Число команд, выполненных последним запуском. */
    var executedCommands: Int = 0
        private set

    /**
     * Загружает программу в память и исполняет её.
     *
     * @param program машинный код программы.
     * @param listener наблюдатель за исполнением.
     * @return число выполненных команд.
     * @throws UvmException при ошибке исполнения.
     */
    fun run(program: ByteArray, listener: CommandListener = CommandListener.NONE): Int {
        memory.loadImage(program)
        val start = Memory.PROGRAM_START
        return execute(start, start + program.size, listener)
    }

    private fun execute(startAddress: Int, endAddress: Int, listener: CommandListener): Int {
        var address = startAddress
        var executed = 0
        while (address < endAddress) {
            val command = Decoder.decode(memory.readWord(address))
            listener.onCommand(address, command)
            execute(command)
            address += Layout.WORD_BYTES
            executed++
        }
        executedCommands = executed
        return executed
    }

    private fun execute(command: Command) {
        when (command) {
            is LoadConstCommand -> operandStack.push(command.value)
            is LoadMemCommand -> operandStack.push(memory.readWord(command.address))
            is StoreMemCommand -> store(command)
            NegCommand -> operandStack.push(negate(operandStack.pop()))
        }
    }

    private fun store(command: StoreMemCommand) {
        val value = operandStack.pop()
        val address = operandStack.pop() + command.offset
        memory.writeWord(address, value)
    }

    private fun negate(value: Int): Int {
        if (value == Int.MIN_VALUE) {
            throw UvmException("unary minus overflow for value $value")
        }
        return -value
    }
}
