<div align="center">

<img src="app/src/main/res/drawable/logo_buddycare.png" width="280" alt="BuddyCare Logo" />

# BuddyCare

![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-11-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-Local-003B57?style=flat-square&logo=sqlite&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth-FFCA28?style=flat-square&logo=firebase&logoColor=black)
![FATEC](https://img.shields.io/badge/FATEC-Indaiatuba-B22222?style=flat-square)

Aplicativo Android voltado para donos de pets gerenciarem seus animais e publicarem anúncios para encontrar cuidadores e passeadores.

Projeto desenvolvido para o Projeto Integrador (P.I.) do 4º semestre do curso de Desenvolvimento de Software Multiplataforma (DSM) na FATEC Indaiatuba.

</div>

---

### O que o app faz

- **Cadastro de Pets:** Registro de cães, gatos e outros animais com nome, raça, porte, data de nascimento (calcula a idade automaticamente) e foto (pela câmera ou galeria).
- **Anúncios de Cuidados:** Publicação de anúncios para passeio, cuidado ou creche pet, podendo vincular um ou mais pets cadastrados, definir preço e observações.
- **Preenchimento de Cidade por GPS:** Pega a cidade e estado atuais usando a localização do celular para facilitar o cadastro do perfil e dos anúncios.
- **Agenda:** Calendário para acompanhar e gerenciar os próximos compromissos e cuidados agendados.
- **Autenticação:** Login e cadastro integrados com o Firebase Authentication, além de suporte para uso offline gravado direto no SQLite local.

---

### Tecnologias usadas

- **Linguagem:** Java 11
- **Plataforma:** Android Studio (SDK mínimo 24 / Android 7.0+)
- **Interface:** XML Layouts e Material Components
- **Banco de Dados Local:** SQLite (`SQLiteOpenHelper`)
- **Autenticação na Nuvem:** Firebase Authentication
- **Localização:** Google Play Services Location (`LocationServices` + `Geocoder`)

---

### Como rodar o projeto

1. Abra o **Android Studio**.
2. Clique em **Open** e selecione esta pasta (`project`).
3. Aguarde o Gradle baixar as dependências e sincronizar.
4. Conecte um celular com depuração USB ativada ou inicie um emulador.
5. Clique no botão de **Run (Play)** no topo do Android Studio.

> **Conta de teste (offline):**  
> Para testar o app sem precisar criar uma conta nova:  
> - **E-mail:** `usuario@email.com`  
> - **Senha:** `senhausuario123`

---

### Autores

- **Enzo Meneghin Lustosa**
- **Gabrielli Campos Quitzau**
- FATEC Indaiatuba — DSM (4º Semestre)
