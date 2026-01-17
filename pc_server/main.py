import time
from connection import BluetoothServer
from executor import ActionExecutor
from decoder import CommandDecoder

def main():
    print("--- Modular Bluetooth Touchpad Server ---")
    
    # Initialize Modules
    server = BluetoothServer()
    executor = ActionExecutor()
    decoder = CommandDecoder(executor)

    try:
        server.start()
        
        while True:
            try:
                # Block until phone connects
                client = server.accept_client()
                
                # Connection Loop
                while True:
                    data = client.recv(1024)
                    if not data:
                        break
                        
                    # Decode and Process
                    text_chunk = data.decode("utf-8", errors="ignore")
                    
                    # Android might send multiple commands at once ("MOVE 1 1\nMOVE 2 2\n")
                    commands = text_chunk.split('\n')
                    
                    for cmd in commands:
                        if cmd.strip():
                            decoder.process_command(cmd)
                    
                    # Ensure any remaining accumulated moves are executed
                    executor.flush_moves()

            except OSError:
                print("Connection lost. Waiting for new connection...")
                # Loop back to accept_client()
            except Exception as e:
                print(f"Unexpected error: {e}")
                
    except KeyboardInterrupt:
        print("\nStopping Server...")
    finally:
        server.close()

if __name__ == "__main__":
    main()