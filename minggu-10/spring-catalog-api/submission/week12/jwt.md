# Jawaban Pertanyaan Week 12: Login dan Proteksi API dengan JWT

## Question 1: Mengapa JWT lebih baik daripada session-based authentication?
JWT bersifat **stateless** (tanpa status di server), sehingga server tidak perlu menyimpan data sesi pengguna di memori atau database/Redis. Seluruh informasi identitas (claims) dan tanda tangan digital sudah dibawa di dalam token oleh client pada setiap request. Hal ini membuat aplikasi jauh lebih mudah di-scale secara horizontal (cocok untuk arsitektur *decoupled* seperti REST API + SPA/Mobile App atau microservices) tanpa memerlukan *sticky sessions*.

## Question 2: Mengapa secret key harus disimpan di environment variable, bukan di application.properties?
Menyimpan secret key langsung di `application.properties` berisiko tinggi membuat secret tersebut ikut ter-commit dan terekspos di repository Git (terutama jika repository bersifat publik atau dibagikan). Dengan menggunakan environment variable (`${JWT_SECRET}`), nilai secret tetap terpisah dari source code, lebih aman, dan mudah diganti sesuai lingkungan deployment (lokal, staging, atau produksi) tanpa mengubah kode aplikasi.

## Question 3: Mengapa JwtAuthenticationFilter harus berjalan sebelum UsernamePasswordAuthenticationFilter?
Karena pada autentikasi berbasis JWT, pengguna tidak mengirimkan username dan password melalui form login pada setiap request ke endpoint yang dilindungi, melainkan mengirimkan header `Authorization: Bearer <token>`. `JwtAuthenticationFilter` harus berjalan lebih awal agar token dapat dibaca, divalidasi, dan identitasnya (`Authentication`) segera dimasukkan ke `SecurityContextHolder`. Dengan begitu, saat request mencapai filter otorisasi Spring Security berikutnya, pengguna sudah dianggap terautentikasi.

## Question 4: Mengapa endpoint `/api/auth/**` harus public, sedangkan `/api/products/**` harus authenticated?
Endpoint `/api/auth/**` (seperti `/api/auth/login`) harus bersifat public agar pengguna yang belum memiliki token tetap dapat mengirimkan kredensial untuk login dan memperoleh JWT. Sebaliknya, `/api/products/**` berisi data dan operasi bisnis (GET, POST, PUT, DELETE) yang harus dilindungi (`authenticated`) agar hanya pengguna yang membawa JWT valid saja yang dapat mengakses atau memodifikasi data produk.

## Question 5: Mengapa token yang sudah dikirim dari browser masih valid setelah logout di frontend?
Karena JWT bersifat **stateless** dan self-contained. Aksi logout di frontend hanya menghapus token dari `localStorage` browser (`localStorage.removeItem('jwtToken')`), bukan mencabut (*revoke*) token di sisi server. Selama token tersebut belum melewati masa berlakunya (*expiration*) dan tanda tangannya masih cocok dengan secret key server, siapa pun yang masih menyimpan salinan string token tersebut tetap dapat menggunakannya sampai token kedaluwarsa.