# CentralDesk

Aplicativo Android para gestão de chamados de suporte técnico, com controle de empresas atendidas, localização do atendimento, dashboard de indicadores e geração de relatórios em PDF.

Projeto acadêmico desenvolvido para a disciplina de Desenvolvimento Mobile (FACEMP).

## Funcionalidades

- **Login com biometria** — autenticação por usuário/senha ou impressão digital (`AtividadeLogin`, `BiometricPrompt`).
- **Gestão de empresas** — cadastro, edição, listagem e exclusão de empresas atendidas (nome, CNPJ, endereço, telefone).
- **Gestão de chamados** — abertura, edição e conclusão de chamados vinculados a uma empresa, com descrição, horário de início/fim e status.
- **Localização automática** — captura de latitude/longitude do atendimento via Google Play Services e conversão em endereço legível (`LocalizacaoUtil` + `Geocoder`).
- **Dashboard** — indicadores de chamados (abertos, concluídos, tempo médio de atendimento) com filtro por período customizado.
- **Relatórios em PDF** — geração de relatório de chamados por período, exportado e compartilhável (`GeradorPdfRelatorio`).
- **Persistência local** — dados armazenados em banco SQLite via Room, sem dependência de backend externo.

## Tecnologias

| Categoria       | Tecnologia                                  |
|-----------------|----------------------------------------------|
| Linguagem       | Java 11                                       |
| UI              | Android Views + View Binding, Material Components, Navigation Component |
| Persistência    | Room (SQLite)                                 |
| Arquitetura     | ViewModel + LiveData (MVVM)                   |
| Localização     | Google Play Services Location + Geocoder      |
| Autenticação    | AndroidX Biometric                            |
| Relatórios      | Android `PdfDocument` API                     |
| Build           | Gradle (Kotlin DSL), AGP 8.10.1               |

**Requisitos mínimos:** `minSdk 24` · `targetSdk 35` · `compileSdk 35`

## Estrutura do projeto

```
app/src/main/java/facemp/edu/br/chamados/
├── AtividadeLogin.java              # Tela de login (senha + biometria)
├── SplashActivity.java              # Splash screen inicial
├── MainActivity.java                # Activity principal com NavHost
├── Chamado.java / ChamadoDao.java   # Entidade e DAO de chamados
├── ChamadoRepository.java / ChamadoViewModel.java
├── ChamadoAdapter.java              # Adapter da lista de chamados
├── FragmentoListaChamados.java
├── FragmentoAdicionarEditarChamado.java
├── Empresa.java / EmpresaDao.java   # Entidade e DAO de empresas
├── EmpresaRepository.java / EmpresaViewModel.java
├── EmpresaAdapter.java
├── FragmentoListaEmpresas.java
├── FragmentoAdicionarEditarEmpresa.java
├── FragmentoDashboard.java          # Indicadores e filtro de período
├── DialogSelecionarPeriodo.java     # Diálogo de seleção de período p/ relatório
├── GeradorPdfRelatorio.java         # Geração de relatório em PDF
├── LocalizacaoUtil.java             # Geocoding de coordenadas
├── AppDatabase.java                 # Configuração do Room
└── DateConverter.java               # TypeConverter de datas para o Room
```

## Como executar

### Pré-requisitos

- [Android Studio](https://developer.android.com/studio) (Koala ou superior recomendado)
- JDK 11
- Um dispositivo/emulador Android com API 24+

### Passos

1. Clone o repositório:
   ```bash
   git clone <url-do-repositorio>
   cd chamados
   ```
2. Abra a pasta do projeto no Android Studio e aguarde a sincronização do Gradle.
3. Conecte um dispositivo físico ou inicie um emulador.
4. Execute o app (`Run > Run 'app'` ou `Shift+F10`).

Alternativamente, via linha de comando:

```bash
./gradlew assembleDebug
```

O APK gerado fica em `app/build/outputs/apk/debug/`.

### Login de demonstração

O login atual é fixo, apenas para fins de demonstração do fluxo (sem backend de autenticação):

- **Usuário:** `admin`
- **Senha:** `123`

A opção de login por digital utiliza a biometria já cadastrada no dispositivo/emulador.

## Banco de dados

O app usa Room com banco local `chamados_database`, contendo as tabelas `chamados` e `empresas`. As migrações usam `fallbackToDestructiveMigration()`, ou seja, alterações de schema durante o desenvolvimento recriam o banco (dados locais são perdidos).

## Permissões utilizadas

- Localização (para registrar automaticamente onde o chamado foi atendido)
- Biometria (para login por impressão digital)

## Licença

Projeto acadêmico sem licença definida. Uso educacional.
