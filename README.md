# 📇 Agenda de Contatos (`02-agenda-contatos`)

A **Agenda de Contatos** é o segundo módulo integrado do ecossistema do projeto **Infinite Sprint**, desenvolvido pela equipe **Lepus Studio** para a disciplina de Programação Orientada a Objetos (POO).

Trata-se de uma aplicação desktop em **Java** com interface gráfica desenvolvida em **Java Swing / AWT**, focada em operações **CRUD** (Criação, Leitura, Atualização e Remoção) com persistência de dados local em arquivo **CSV** (`contatos.csv`), garantindo que todas as informações registradas permaneçam salvas mesmo após o encerramento do programa.

---

## 🎯 Objetivos e Funcionalidades

- **Operações CRUD Completas:** Gerenciamento estruturado de registros de contatos diretamente pela interface gráfica (e com suporte a testes via console).
- **Atributos de Cadastro:** Cada contato armazenado conta com informações essenciais:
  - Nome
  - Número de telefone
  - Endereço de e-mail
  - Informações complementares / identificador
- **Mecanismo de Pesquisa e Navegação:** Consulta rápida de contatos e alternância fluida entre telas (`TelaInicial` e `TelaAgenda`) gerenciada via `CardLayout`.
- **Interface Personalizada:** Visual estilizado com componentes Swing customizados (`Componentes.java`), carregamento de recursos gráficos (`Imagens.java`) e tipografia pixelada (`PixelFonte.java`).
- **Persistência Local e Offline:** Armazenamento e leitura direta no arquivo `contatos.csv`, garantindo funcionamento 100% offline sem dependência de conexão com a internet ou servidores externos.

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java (configurado com sistema de módulos em `module-info.java` utilizando `requires java.desktop`)
- **Interface Gráfica:** Java Swing e Java AWT (`JFrame`, `JPanel`, `CardLayout`, componentes customizados)
- **Persistência de Dados:** Arquivo tabular local (`contatos.csv`)
- **Ambiente de Desenvolvimento:** Eclipse IDE

---

## 🚀 Como Executar o Projeto

1. Clone ou faça o download deste repositório (`02-agenda-contatos`).
2. Abra o **Eclipse IDE** e importe o projeto existente (`File > Import > General > Existing Projects into Workspace`).
3. Verifique se o JDK está configurado no *Build Path* e se o arquivo `module-info.java` inclui `requires java.desktop;`.
4. Navegue até `src/br/edu/principal/`, abra a classe principal (`JanelaAgenda.java` ou `TelaInicial.java`) e execute como **Java Application** (`Run As > Java Application`).

---

## 📁 Estrutura do Diretório

A organização do repositório separa código-fonte, recursos visuais, documentação técnica e materiais de suporte:

```text
02-agenda-contatos/
├── .settings/                 
├── bin/                       
├── database/                   
│   ├── DER/                   
│   ├── DL/                     
│   └── scripts/              
│
├── docs/                      
│   ├── diagrams/                
│   ├── presentations/          
│   ├── ui-ux/                
│   │   ├── mockups/            
│   │   ├── prototypes/       
│   │   └── wireframes/        
│   └── uml/                   
│
├── resources/                 
│   ├── icons/                
│   └── images/                
│
├── src/                        
│   ├── module-info.java         
│   └── br/edu/principal/
│       ├── Agenda.java         
│       ├── AgendaConsole.java  
│       ├── Componentes.java    
│       ├── Contato.java      
│       ├── Imagens.java         
│       ├── JanelaAgenda.java  
│       ├── PixelFonte.java 
│       ├── RecursosAgenda.java
│       ├── TelaAgenda.java
│       └── TelaInicial.java
│
├── support/       
│   ├── documents/       
│   ├── references/     
│   ├── tutorials/    
│   └── videos/             
│
├── .classpath                    # Configuração do classpath do Eclipse
├── .gitignore                    # Regras de exclusão do Git
├── .project                      # Metadados do projeto Eclipse (Agenda)
└── README.md                     # Documentação principal do repositório

