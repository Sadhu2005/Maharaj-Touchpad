import pyautogui
from pynput.keyboard import Controller, Key

class ActionExecutor:
    def __init__(self):
        self.keyboard = Controller()
        pyautogui.FAILSAFE = False 
        
        self.move_accumulator = {'x': 0, 'y': 0, 'count': 0}
        self.BATCH_SIZE = 2 

    def queue_move(self, dx, dy):
        self.move_accumulator['x'] += dx
        self.move_accumulator['y'] += dy
        self.move_accumulator['count'] += 1
        if self.move_accumulator['count'] >= self.BATCH_SIZE:
            self.flush_moves()

    def flush_moves(self):
        if self.move_accumulator['count'] > 0:
            pyautogui.move(self.move_accumulator['x'], self.move_accumulator['y'], _pause=False)
            self.move_accumulator = {'x': 0, 'y': 0, 'count': 0}

    def scroll(self, amount):
        self.flush_moves()
        pyautogui.scroll(amount)

    def left_click(self):
        self.flush_moves()
        pyautogui.click()

    def right_click(self):
        self.flush_moves()
        pyautogui.rightClick()
        
    def double_click(self):
        self.flush_moves()
        pyautogui.doubleClick()

    def mouse_down(self):
        self.flush_moves()
        pyautogui.mouseDown()

    def mouse_up(self):
        self.flush_moves()
        pyautogui.mouseUp()

    def type_key(self, key_str):
        self.flush_moves()
        if len(key_str) == 1:
            self.keyboard.type(key_str)
        else:
            self._press_special(key_str)

    def combo_keys(self, keys_list):
        self.flush_moves()
        pyautogui.hotkey(*keys_list)

    def _press_special(self, key_name):
        # MAPPING NEW KEYS HERE
        key_map = {
            "enter": Key.enter, "space": Key.space, "backspace": Key.backspace,
            "tab": Key.tab, "esc": Key.esc, 
            "shift": Key.shift, "ctrl": Key.ctrl_l, "alt": Key.alt_l, 
            "win": Key.cmd, "capslock": Key.caps_lock,
            "delete": Key.delete, "up": Key.up, "down": Key.down,
            "left": Key.left, "right": Key.right,
            "printscreen": Key.print_screen,
            
            # Media Keys (Using pyautogui for these as pynput can be tricky with media)
            "volumeup": "volumeup",
            "volumedown": "volumedown",
            "volumemute": "volumemute",
            "playpause": "playpause"
        }

        key_lower = key_name.lower()

        if key_lower in key_map:
            val = key_map[key_lower]
            if isinstance(val, str):
                # Use PyAutoGUI for media keys
                pyautogui.press(val)
            else:
                # Use Pynput for standard keys
                self.keyboard.press(val)
                self.keyboard.release(val)