package uvm.vm

import uvm.model.Command

/**
 * Наблюдатель за исполнением программы.
 *
 * Используется для трассировки: интерпретатор сообщает адрес команды
 * и её промежуточное представление перед выполнением.
 */
fun interface CommandListener {

    /**
     * Вызывается перед выполнением команды.
     *
     * @param address адрес команды в памяти.
     * @param command разобранная команда.
     */
    fun onCommand(address: Int, command: Command)

    companion object {

        /** Наблюдатель, который игнорирует события исполнения. */
        val NONE = CommandListener { _, _ -> }
    }
}
