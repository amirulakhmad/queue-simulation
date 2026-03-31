import tkinter as tk
from tkinter import ttk, messagebox
from collections import deque
import threading

class QueueSimulationGUI:
    def __init__(self, root):
        self.root = root
        self.root.title("Sistem Antrian Bank")
        self.root.geometry("800x600")
        self.root.configure(bg='#f0f0f0')
        
        # Menggunakan deque (linked list) untuk struktur data Queue
        self.queue = deque()
        self.counter = 0
        
        self.create_widgets()
        
    def speak(self, text):
        """Fitur panggilan suara"""
        def speak_thread():
            try:
                # Menggunakan pyttsx3 untuk suara
                import pyttsx3
                engine = pyttsx3.init()
                engine.setProperty('rate', 150)
                engine.say(text)
                engine.runAndWait()
                engine.stop()
            except:
                try:
                    # Fallback untuk Windows
                    import win32com.client
                    speaker = win32com.client.Dispatch("SAPI.SpVoice")
                    speaker.Speak(text)
                except:
                    pass
        
        thread = threading.Thread(target=speak_thread)
        thread.daemon = True
        thread.start()
    
    def create_widgets(self):
        # Main frame
        main_frame = ttk.Frame(self.root)
        main_frame.pack(fill=tk.BOTH, expand=True, padx=10, pady=10)
        
        # Top frame
        top_frame = ttk.LabelFrame(main_frame, text="Ambil Antrian", padding=10)
        top_frame.pack(fill=tk.X, pady=(0, 10))
        
        # Input nama
        ttk.Label(top_frame, text="Nama:").grid(row=0, column=0, padx=5, pady=5, sticky='w')
        self.name_entry = ttk.Entry(top_frame, width=30)
        self.name_entry.grid(row=0, column=1, padx=5, pady=5)
        
        # Tombol ambil antrian
        take_btn = ttk.Button(top_frame, text="Ambil Antrian", command=self.take_queue)
        take_btn.grid(row=0, column=2, padx=5, pady=5)
        
        # Tombol panggil antrian
        call_btn = ttk.Button(top_frame, text="Panggil Antrian", command=self.call_queue)
        call_btn.grid(row=0, column=3, padx=5, pady=5)
        
        # Tombol tampilkan antrian
        show_btn = ttk.Button(top_frame, text="Tampilkan Antrian", command=self.show_queue)
        show_btn.grid(row=0, column=4, padx=5, pady=5)
        
        # Frame untuk menampilkan antrian yang dipanggil
        call_frame = ttk.LabelFrame(main_frame, text="Antrian Dipanggil", padding=10)
        call_frame.pack(fill=tk.X, pady=(0, 10))
        
        self.called_label = ttk.Label(call_frame, text="-", font=('Arial', 14, 'bold'))
        self.called_label.pack()
        
        # Frame untuk menampilkan daftar antrian
        list_frame = ttk.LabelFrame(main_frame, text="Daftar Antrian", padding=10)
        list_frame.pack(fill=tk.BOTH, expand=True)
        
        # Listbox untuk menampilkan antrian
        self.queue_listbox = tk.Listbox(list_frame, font=('Arial', 11), height=15)
        self.queue_listbox.pack(fill=tk.BOTH, expand=True)
        
        # Scrollbar
        scrollbar = ttk.Scrollbar(self.queue_listbox, orient=tk.VERTICAL, command=self.queue_listbox.yview)
        self.queue_listbox.configure(yscrollcommand=scrollbar.set)
        scrollbar.pack(side=tk.RIGHT, fill=tk.Y)
        
        # Status bar
        self.status_label = ttk.Label(self.root, text="Jumlah antrian: 0", relief=tk.SUNKEN, anchor=tk.W)
        self.status_label.pack(side=tk.BOTTOM, fill=tk.X)
    
    def take_queue(self):
        """Fitur ambil antrian - meminta input nama, nomor digenerate otomatis"""
        name = self.name_entry.get().strip()
        
        if not name:
            messagebox.showwarning("Peringatan", "Masukkan nama terlebih dahulu!")
            return
        
        # Generate nomor antrian otomatis
        self.counter += 1
        customer = {'number': self.counter, 'name': name}
        self.queue.append(customer)
        
        # Tampilkan data dalam antrian
        self.show_queue()
        
        # Clear input
        self.name_entry.delete(0, tk.END)
        
        messagebox.showinfo("Sukses", 
                           f"Antrian berhasil diambil!\nNomor: {customer['number']}\nNama: {customer['name']}")
    
    def call_queue(self):
        """Fitur panggil antrian - menampilkan dan memanggil dengan suara"""
        if not self.queue:
            messagebox.showwarning("Peringatan", "Tidak ada antrian!")
            return
        
        # Ambil antrian pertama
        customer = self.queue.popleft()
        
        # Menampilkan nomor dan nama yang dipanggil
        self.called_label.config(text=f"Nomor {customer['number']} - {customer['name']}")
        
        # Panggilan suara
        voice_text = f"Nomor antrian {customer['number']}, {customer['name']}, silakan menuju loket"
        self.speak(voice_text)
        
        # Tampilkan data antrian yang tersisa
        self.show_queue()
        
        messagebox.showinfo("Panggil Antrian", 
                           f"Panggilan Antrian:\nNomor: {customer['number']}\nNama: {customer['name']}")
    
    def show_queue(self):
        """Fitur tampilkan data yang ada dalam antrian (nomor dan nama)"""
        # Clear listbox
        self.queue_listbox.delete(0, tk.END)
        
        # Tampilkan semua antrian
        if len(self.queue) == 0:
            self.queue_listbox.insert(0, "Tidak ada antrian")
        else:
            for customer in self.queue:
                self.queue_listbox.insert(tk.END, f"Nomor: {customer['number']} | Nama: {customer['name']}")
        
        # Update status bar
        self.status_label.config(text=f"Jumlah antrian: {len(self.queue)}")

def main():
    root = tk.Tk()
    app = QueueSimulationGUI(root)
    root.mainloop()

if __name__ == "__main__":
    main()