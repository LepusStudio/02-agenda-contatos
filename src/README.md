# 💻 Código-Fonte (`src/`)

Esta pasta contém todo o código-fonte em **Java** da aplicação **Agenda de Contatos** (`02-agenda-contatos`), desenvolvida pela equipa **Lepus Studio** para a disciplina de Programação Orientada a Objetos (POO), utilizando **Java Swing / AWT** e o sistema de módulos do Java.

## 📂 Estrutura de Ficheiros

```text
src/
├── module-info.java                    # Configuração do módulo Java (requires java.desktop)
└── br/edu/principal/
    ├── Agenda.java                     # Lógica central da agenda e operações de gestão de contactos (CRUD)
    ├── AgendaConsole.java              # Execução e testes de funcionalidades via consola/terminal
    ├── Componentes.java                # Componentes visuais Swing customizados da interface
    ├── Contato.java                    # Classe modelo que representa um contacto
    ├── Imagens.java                    # Carregamento, redimensionamento e gestão de imagens
    ├── JanelaAgenda.java               # Janela principal (JFrame) com navegação via CardLayout
    ├── PixelFonte.java                 # Gestão e carregamento de fontes tipográficas pixeladas
    ├── RecursosAgenda.java             # Utilitários, constantes e recursos da aplicação
    ├── TelaAgenda.java                 # Ecrã principal de consulta, cadastro, edição e remoção de contactos
    └── TelaInicial.java                # Ecrã inicial de abertura da aplicação
