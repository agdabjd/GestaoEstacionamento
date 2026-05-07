# Gestao Estacionamento

---

## Sistema de Gestão de Estacionamento

Projeto desenvolvido para a disciplina de Desenvolvimento de Aplicações Mobile I, composto por dois aplicativos Android integrados via Firebase:

* Aplicativo do Usuário
* Aplicativo do Gestor

O sistema permite o gerenciamento de vagas de estacionamento em tempo real.

---

## Tecnologias utilizadas

* Java
* Android Studio
* Firebase Firestore
* Material Design

---

## Funcionalidades

### App do Usuário

* Login utilizando número de telefone
* Visualização das vagas em tempo real
* Identificação visual das vagas:

  * Verde → disponível
  * Cinza → ocupada
  * Amarelo → reservada pelo usuário
* Reserva de vaga
* Cadastro de:

  * placa do veículo
  * duração da estadia
* Visualização do valor atual da hora do estacionamento

---

### App do Gestor

* Visualização completa das vagas
* Liberação de vagas ocupadas
* Atualização automática do faturamento
* Controle financeiro
* Alteração do valor cobrado por hora
* Visualização do total faturado

---

## Estrutura do Firebase

### Coleção `vagas`

```json
{
  "numero": 1,
  "esta_ocupada": false
}
```

### Coleção `reservas`

```json
{
  "vaga_id": 1,
  "telefone_usuario": "44999999999",
  "placa": "ABC1234",
  "duracao": 2,
  "valor": 20,
  "esta_ativa": true
}
```

### Documento `config/sistema`

```json
{
  "valor_hora": 10,
  "total_faturado": 0
}
```

---

# Como executar o projeto

1. Clonar o repositório

2. Abrir os projetos no Android Studio

3. Configurar o Firebase:

* criar projeto no Firebase
* adicionar o arquivo `google-services.json`
* ativar Firestore Database

4. Executar os aplicativos em um emulador ou dispositivo Android

---

## Estrutura do projeto

```plaintext
/usuario-estacionamento
/gestor-estacionamento
```

---

## Observações

Este projeto foi desenvolvido com fins acadêmicos e possui foco em integração mobile com Firebase, sincronização em tempo real e gerenciamento básico de estacionamento.

---

## Alunas

Agda Beatriz Jedliczka Domingues, RA 60000631
Letícia Masquietto de Oliveira Silva, RA 60300765