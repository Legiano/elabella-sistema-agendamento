# 💅 ElaBella – Sistema de Agendamento para Salões de Beleza

O **ElaBella** é um sistema web desenvolvido para facilitar o gerenciamento de salões de beleza, manicures, pedicures e estúdios de estética.  
A aplicação permite **cadastrar clientes, serviços e controlar agendamentos**, oferecendo organização, agilidade e redução de erros comuns em métodos manuais (agenda física, WhatsApp, cadernos, etc.).

---

## 🚀 Tecnologias Utilizadas

### **Backend**
- **Java 17**
- **Spring Boot 3**
- **Spring MVC**
- **Spring Security**
- **Spring Data JPA**
- **Hibernate**
- **Validation API**
- **MySQL** (produção)
- **H2 Database** (testes)

### **Frontend**
- **HTML5**
- **CSS3**
- **JAVASCRIPT**
- **Bootstrap 5.3**
- **Thymeleaf**
- **Font Awesome**

---

## 🧱 Arquitetura do Sistema

A aplicação utiliza o padrão **MVC (Model–View–Controller)**:

- **Model:** entidades JPA e regras de negócios  
- **View:** páginas HTML usando Thymeleaf  
- **Controller:** rotas, validações e integração entre view e model  

Além disso, o projeto possui:

- Autenticação com Spring Security  
- Controle de permissões (Admin / Cliente)  
- Validação de formulários  
- Testes com H2  
- Repositórios JPA personalizados para consultas complexas  

---

## 🎯 Objetivos do Projeto

### **Objetivo Geral**
Criar uma plataforma digital que **centralize, automatize e otimize** o processo de agendamento de serviços de beleza.

### **Objetivos Específicos**
- Disponibilizar sistema de agendamento 24h
- Evitar conflitos de horário entre profissionais
- Melhorar comunicação com os clientes
- Facilitar gestão de serviços e clientes
- Oferecer uma interface clara, rápida e responsiva
- Garantir segurança dos dados com autenticação

---

## ✨ Funcionalidades

### 🔐 **Autenticação**
- Login seguro (Spring Security)
- Perfis: **Administrador** e **Cliente**
- Criação automática de usuários padrão na inicialização

### 👨‍💻 **Área do Administrador**
- Gerenciamento de clientes
- Cadastro / edição / remoção de serviços
- Cadastro / edição / remoção de agendamentos
- Controle de profissionais por serviço
- Preço e duração de serviço definidos automaticamente
- Consulta de agenda ordenada por dia e hora
- Bloqueio de exclusão de serviços com agendamentos vinculados
- Validação de conflitos de horário (por profissional)

### 👩‍💅 **Área do Cliente**
- Visualização de serviços
- Agendamento online
- Cancelamento de agendamentos futuros
- Histórico de agendamentos
- Validação de conflitos e horários indisponíveis

---

## 🔥 Lógica de Conflito de Horários

Um agendamento só é aceito se:

- For **no futuro**
- Não houver outro agendamento no mesmo horário
- For atendido pelo **mesmo profissional**
- O status do agendamento existente não for **CANCELADO**

O algoritmo utiliza:

```sql
DATE_ADD(a.data_hora, INTERVAL s.duracao_minutos MINUTE)
