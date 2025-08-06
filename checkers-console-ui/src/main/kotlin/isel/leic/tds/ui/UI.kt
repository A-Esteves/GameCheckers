package isel.leic.tds.ui


/**
 * cmds is a Map<String, CommandOop>, e.g.:
 *   "QUIT" to QuitCommandOop,
 *   "START" to StartCommandOop,
 */
fun <T> readCommandsOop(cmds: Map<String, CommandOop<T>>) {
    var context: T? = null
    while(true) {
        /**
         * E.g. words = ["play", "3f", "4d"]
         */
        print("> ")
        val words = readln().trim().split(" ")
        val cmdName = words[0].uppercase()
        val cmd: CommandOop<T>? = cmds[cmdName]
        if(cmd == null) {
            println("Invalid command $cmdName")
            continue
        }
        val args = words.drop(1) // e.g. ["play", "3f", "4d"]
        try {
            context = cmd.action(context, args)
            if(context == null) break
            cmd.show(context)
        }
        catch(e:Exception) {
            println(e.message)
        }
    }
}
