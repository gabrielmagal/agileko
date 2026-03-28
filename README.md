# Agileko

Bem-vindo ao repositório do Agileko!

Este projeto foi desenvolvido para ter um gerenciamento simples e fácil de projetos e tarefas. Utilizando tecnologias Java (Spring Boot) para o backend e React (Vite) para o frontend.

## 🚀 Como rodar o projeto

1. **Pré-requisitos:**
   - Docker e Docker Compose instalados na máquina.

2. **Subindo a aplicação:**
   - No diretório raiz do projeto, execute o comando abaixo:

     ```sh
     docker compose up -d
     ```
   - Isso irá subir tanto o backend quanto o frontend automaticamente.

3. **Acessando a aplicação:**
   - O frontend estará disponível em: [http://localhost:3000](http://localhost:3000)
   - O backend estará disponível em: [http://localhost:8080](http://localhost:8080)

## 🛠️ Tecnologias Utilizadas
- **Backend:** Java, Spring Boot, JPA, Hibernate
- **Frontend:** React, Vite, TypeScript
- **Banco de Dados:** H2
- **Containerização:** Docker, Docker Compose

## 📋 Decisões Técnicas e Trade-offs

- **Cobertura de Testes (Backend e Frontend):**
  - *Decisão:* Investimento em cobertura de testes automatizados para backend (Spring Boot) e frontend (React), garantindo confiabilidade e facilitando manutenção.
  - *Trade-off:* Maior tempo de desenvolvimento, mas redução de riscos de regressão e aumento da qualidade.

- **Banco de Dados em Memória (H2):**
  - *Decisão:* Uso do H2 para facilitar setup e testes rápidos, sem necessidade de infraestrutura adicional.
  - *Trade-off:* Utilizado pela facilidade e para não precisar subir um novo container como o postgresql para configurações...

- **Gestão de Usuários e Perfis:**
  - *Decisão:* Qualquer usuário pode criar uma conta e, após logado, alternar entre perfis MEMBRO e ADMINISTRADOR.
  - *Trade-off:* Flexibilidade para testes e demonstração, mas em produção exigiria regras de segurança mais rígidas.

- **Funcionalidades de Usuário:**
  - *Decisão:* Usuários podem criar novos usuários e editar suas próprias configurações.
  - *Trade-off:* Facilita avaliação do sistema, mas pode ser ajustado conforme regras de negócio reais.

- **Gestão de Projetos e Relatórios:**
  - *Decisão:* Navegação para criação de projetos, visualização de relatórios e associação de membros aos projetos.
  - *Trade-off:* Estrutura modular e escalável, mas exige integração entre diferentes domínios do sistema.

- **Regras de Cartões (Kanban):**
  - *Decisão:* Cartões seguem regras de negócio, como não permitir mover de DONE para TODO, conforme especificado no desafio.
  - *Trade-off:* Garante aderência ao fluxo esperado, mas pode exigir ajustes para cenários mais complexos.

- **Cobertura Quase Total:**
  - *Decisão:* O sistema possui cobertura de testes próxima de 100%, abrangendo os principais fluxos e regras de negócio.
  - *Trade-off:* Alguns detalhes ainda podem ser aprimorados, mas a base está sólida para evolução.

## 👤 Autor
- [Gabriel Almeida](https://www.linkedin.com/in/gabriel-magal/)

## Imagens

![1](https://i.imgur.com/EGul4mA.png)
![2](https://i.imgur.com/IDdXSt7.png)

---

Sinta-se à vontade para entrar em contato para dúvidas ou sugestões!
