import socket

class BluetoothServer:
    def __init__(self):
        self.server_socket = None
        self.client_socket = None
        # Note: Native Windows sockets don't support broadcasting UUIDs easily.
        # We will connect using standard RFCOMM on Channel 4.

    def start(self):
        """Setup the Bluetooth server using Native Windows Sockets"""
        print("Setting up Native Bluetooth Server...")
        
        try:
            # Create a native Bluetooth RFCOMM socket
            self.server_socket = socket.socket(socket.AF_BLUETOOTH, socket.SOCK_STREAM, socket.BTPROTO_RFCOMM)
            
            # Bind to "Any Adapter" on Channel 4
            # If Channel 4 fails, try changing this number to 3, 5, or 6
            port = 4
            self.server_socket.bind((socket.BDADDR_ANY, port))
            self.server_socket.listen(1)

            print(f"Waiting for connection on RFCOMM channel {port}...")
            print("IMPORTANT: Make sure your phone is PAIRED to this laptop first!")

        except Exception as e:
            print(f"Error starting server: {e}")
            print("Try turning Bluetooth OFF and ON again on the laptop.")

    def accept_client(self):
        """Block until a phone connects"""
        if not self.server_socket:
            return None
            
        self.client_socket, client_info = self.server_socket.accept()
        print(f"Accepted connection from {client_info}")
        return self.client_socket

    def close(self):
        if self.client_socket:
            self.client_socket.close()
        if self.server_socket:
            self.server_socket.close()