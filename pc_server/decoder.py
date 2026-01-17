class CommandDecoder:
    def __init__(self, executor):
        self.executor = executor

    def process_command(self, data_string):
        """
        Parses commands received from Android.
        Example inputs: 
        - "MOVE 10 -20"
        - "LEFT_CLICK"
        - "TYPE a"
        """
        try:
            # 1. Clean up the string (remove spaces/newlines at ends)
            data_string = data_string.strip()
            if not data_string:
                return

            # 2. Split command and args: "MOVE 10 20" -> ["MOVE", "10 20"]
            # We split only once (maxsplit=1) so we keep the arguments together
            parts = data_string.split(" ", 1)
            cmd = parts[0].upper()
            
            # --- MOVEMENT ---
            if cmd == "MOVE":
                # Expecting format: "MOVE 10 20"
                if len(parts) > 1:
                    args = parts[1].split()
                    if len(args) >= 2:
                        dx, dy = int(args[0]), int(args[1])
                        self.executor.queue_move(dx, dy)

            # --- CLICKS ---
            elif cmd == "LEFT_CLICK":
                self.executor.left_click()
            
            elif cmd == "RIGHT_CLICK":
                self.executor.right_click()
            
            elif cmd == "DOUBLE_CLICK":
                self.executor.double_click()
                
            elif cmd == "MOUSE_DOWN":
                self.executor.mouse_down()
                
            elif cmd == "MOUSE_UP":
                self.executor.mouse_up()

            # --- SCROLL ---
            elif cmd == "SCROLL":
                # Expecting format: "SCROLL 0 10" (We use the 2nd number for vertical scroll)
                if len(parts) > 1:
                    args = parts[1].split()
                    if len(args) >= 2:
                        dy = int(args[1])
                        self.executor.scroll(dy)

            # --- KEYBOARD ---
            elif cmd == "TYPE":
                # Expecting format: "TYPE a" or "TYPE Hello World"
                if len(parts) > 1:
                    char = parts[1]
                    self.executor.type_key(char)
            
            elif cmd == "KEYPRESS":
                 # Expecting format: "KEYPRESS enter" or "KEYPRESS backspace"
                 if len(parts) > 1:
                     key = parts[1]
                     self.executor.type_key(key)

            elif cmd == "COMBO":
                # Expecting format: "COMBO ctrl c"
                if len(parts) > 1:
                    keys = parts[1].split()
                    self.executor.combo_keys(keys)

            # Debug print to see what's happening
            # print(f"Executed: {cmd}") 

        except Exception as e:
            print(f"Decoder Error processing '{data_string}': {e}")