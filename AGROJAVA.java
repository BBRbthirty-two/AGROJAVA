import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;

public class AGROJAVA {

    static Scanner scanner = new Scanner(System.in).useLocale(Locale.US);
    static double[] diasChuva = new double[7];
    static String[] nomesDias = {
        "Segunda-feira", "Terça-feira", "Quarta-feira",
        "Quinta-feira", "Sexta-feira", "Sábado", "Domingo"
    };
    static int[][] matrizUmidade = new int[4][4];
    static boolean chuvasCadastradas = false;
    static boolean talhoesCadastrados = false;
    static String ultimaDataCadastrada = "";

    static String ARQUIVO_CHUVAS = "historico_chuvas.csv";
    static String ARQUIVO_TALHOES = "mapa_umidade.csv";
    static String ARQUIVO_RELATORIO = "relatorio_fazenda.txt";

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        menuPrincipal();
        scanner.close();
    }

    // RF03: Menu construído com do-while e switch-case
    public static void menuPrincipal() {
        int opcao;
        do {
            System.out.println("\n===== SISTEMA INTEGRADO DO AGRONEGÓCIO (AGROJAVA) =====");
            System.out.println("1) Cadastrar Dados (Chuvas da Semana e Umidade dos Talhões)");
            System.out.println("2) Exibir Mapa do Campo");
            System.out.println("3) Relatório de Alertas de Irrigação");
            System.out.println("4) Consultar Histórico de Chuvas");
            System.out.println("5) Identificar Semana Mais Chuvosa");
            System.out.println("6) Dashboard Climático");
            System.out.println("7) Relatório Gerencial da Fazenda");
            System.out.println("8) Exportar Relatório da Fazenda (.txt)");
            System.out.println("0) Sair");
            System.out.print("Escolha uma opção: ");

            opcao = scanner.nextInt();
            scanner.nextLine(); // Consome quebra de linha pendente

            switch (opcao) {
                case 1:
                    cadastrarChuvas();
                    cadastrarTalhoes();
                    break;
                case 2:
                    exibirMapaCampo();
                    break;
                case 3:
                    gerarRelatorioIrrigacao();
                    break;
                case 4:
                    consultarHistoricoChuvas();
                    break;
                case 5:
                    identificarSemanaMaisChuvosa();
                    break;
                case 6:
                    gerarDashboardClimatico();
                    break;
                case 7:
                    gerarRelatorioGerencial();
                    break;
                case 8:
                    exportarRelatorio();
                    break;
                case 0:
                    System.out.println("Encerrando o sistema AgroJava...");
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
                    break;
            }
        } while (opcao != 0);
    }

    // RF01 e RF04: Cadastro de chuvas da semana e gravação em CSV
    public static void cadastrarChuvas() {
        System.out.println("\n--- CADASTRO DE CHUVAS DA SEMANA ---");
        System.out.print("Informe a data da semana (dd/MM/yyyy): ");
        String dataSemana = scanner.nextLine().trim();
        ultimaDataCadastrada = dataSemana;

        double total = 0;
        int indiceMaior = 0;

        for (int i = 0; i < diasChuva.length; i++) {
            double valor;
            do {
                System.out.print("Chuva de " + nomesDias[i] + " (mm): ");
                valor = scanner.nextDouble();
                if (valor < 0) {
                    System.out.println("Valor inválido. Informe um volume maior ou igual a 0.");
                }
            } while (valor < 0);

            diasChuva[i] = valor;
            total += diasChuva[i];
            if (diasChuva[i] > diasChuva[indiceMaior]) {
                indiceMaior = i;
            }
        }
        scanner.nextLine(); // Consome quebra de linha pendente

        double media = total / diasChuva.length;
        chuvasCadastradas = true;

        System.out.printf("Média semanal de pluviosidade: %.1f mm%n", media);
        System.out.printf("Total acumulado na semana: %.1f mm%n", total);
        System.out.printf("Dia com maior índice de chuva: %s (%.1f mm)%n",
                nomesDias[indiceMaior], diasChuva[indiceMaior]);

        salvarHistoricoChuvas(dataSemana, diasChuva, media, total);
    }

    // RF04: Salvar histórico de chuvas em modo append
    public static void salvarHistoricoChuvas(String data, double[] chuvas, double media, double total) {
        File arquivo = new File(ARQUIVO_CHUVAS);
        boolean arquivoNovo = !arquivo.exists();

        try {
            if (arquivoNovo) {
                arquivo.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Erro ao criar arquivo de chuvas: " + e.getMessage());
            return;
        }

        double mediaArredondada = (int) (media * 10 + 0.5) / 10.0;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(arquivo, true))) {
            if (arquivoNovo) {
                writer.write("data,seg,ter,qua,qui,sex,sab,dom,media,total");
                writer.newLine();
            }

            String linha = data + ",";
            for (int i = 0; i < chuvas.length; i++) {
                linha += chuvas[i] + ",";
            }
            linha += mediaArredondada + "," + total;

            writer.write(linha);
            writer.newLine();
            System.out.println("Histórico de chuvas salvo em " + arquivo.getName());
        } catch (IOException e) {
            System.out.println("Erro ao salvar histórico de chuvas: " + e.getMessage());
        }
    }

    // RF05: Consultar histórico de chuvas no CSV
    public static void consultarHistoricoChuvas() {
        System.out.println("\n===== HISTÓRICO DE CHUVAS =====");
        File arquivo = new File(ARQUIVO_CHUVAS);
        if (!arquivo.exists()) {
            System.out.println("Nenhum histórico encontrado.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            String linha = reader.readLine(); // Ignora o cabeçalho
            boolean possuiRegistros = false;

            while ((linha = reader.readLine()) != null) {
                if (linha.trim().length() == 0) {
                    continue;
                }
                String[] partes = linha.split(",");
                if (partes.length >= 10) {
                    possuiRegistros = true;
                    System.out.println("Semana: " + partes[0].trim());
                    System.out.println("Média: " + partes[8].trim() + " mm");
                    System.out.println("Total: " + partes[9].trim() + " mm");
                    System.out.println("-------------------------------");
                }
            }

            if (!possuiRegistros) {
                System.out.println("Nenhum registro cadastrado no arquivo.");
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler histórico de chuvas: " + e.getMessage());
        }
    }

    // RF06: Identificar semana com maior volume de chuva
    public static void identificarSemanaMaisChuvosa() {
        System.out.println("\n===== SEMANA MAIS CHUVOSA =====");
        File arquivo = new File(ARQUIVO_CHUVAS);
        if (!arquivo.exists()) {
            System.out.println("Nenhum histórico encontrado.");
            return;
        }

        String semanaMaisChuvosa = "";
        double maiorTotal = 0;
        boolean encontrou = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            reader.readLine(); // Ignora o cabeçalho
            String linha;

            while ((linha = reader.readLine()) != null) {
                if (linha.trim().length() == 0) {
                    continue;
                }
                String[] partes = linha.split(",");
                if (partes.length >= 10) {
                    double totalAtual = Double.parseDouble(partes[9].trim());
                    if (!encontrou || totalAtual > maiorTotal) {
                        maiorTotal = totalAtual;
                        semanaMaisChuvosa = partes[0].trim();
                        encontrou = true;
                    }
                }
            }

            if (encontrou) {
                System.out.println("Semana mais chuvosa: " + semanaMaisChuvosa);
                System.out.printf("Total: %.1f mm%n", maiorTotal);
            } else {
                System.out.println("Nenhum registro válido encontrado.");
            }
        } catch (IOException e) {
            System.out.println("Erro ao processar semana mais chuvosa: " + e.getMessage());
        }
    }

    // RF07: Dashboard climático com indicadores acumulados
    public static void gerarDashboardClimatico() {
        System.out.println("\n===== DASHBOARD =====");
        File arquivo = new File(ARQUIVO_CHUVAS);
        if (!arquivo.exists()) {
            System.out.println("Nenhum histórico encontrado.");
            return;
        }

        int qtdSemanas = 0;
        double volumeAcumulado = 0;
        double maiorChuva = 0;
        double menorChuva = 0;
        String semanaMaior = "";
        String semanaMenor = "";

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            reader.readLine(); // Ignora o cabeçalho
            String linha;

            while ((linha = reader.readLine()) != null) {
                if (linha.trim().length() == 0) {
                    continue;
                }
                String[] partes = linha.split(",");
                if (partes.length >= 10) {
                    String data = partes[0].trim();
                    double totalSemana = Double.parseDouble(partes[9].trim());

                    if (qtdSemanas == 0) {
                        maiorChuva = totalSemana;
                        menorChuva = totalSemana;
                        semanaMaior = data;
                        semanaMenor = data;
                    } else {
                        if (totalSemana > maiorChuva) {
                            maiorChuva = totalSemana;
                            semanaMaior = data;
                        }
                        if (totalSemana < menorChuva) {
                            menorChuva = totalSemana;
                            semanaMenor = data;
                        }
                    }

                    qtdSemanas++;
                    volumeAcumulado += totalSemana;
                }
            }

            if (qtdSemanas > 0) {
                double mediaGeral = volumeAcumulado / qtdSemanas;
                System.out.println("Semanas cadastradas: " + qtdSemanas);
                System.out.printf("Volume acumulado: %.1f mm%n", volumeAcumulado);
                System.out.printf("Maior chuva: %.1f mm (%s)%n", maiorChuva, semanaMaior);
                System.out.printf("Menor chuva: %.1f mm (%s)%n", menorChuva, semanaMenor);
                System.out.printf("Média geral: %.1f mm%n", mediaGeral);
            } else {
                System.out.println("Nenhum registro cadastrado.");
            }
        } catch (IOException e) {
            System.out.println("Erro ao gerar dashboard climático: " + e.getMessage());
        }
    }

    public static String obterCodigoTalhao(int linha, int coluna) {
        char letraLinha = (char) ('A' + linha);
        return "" + letraLinha + (coluna + 1);
    }

    // RF09: Classificação automática dos talhões
    public static String classificarTalhao(int umidade) {
        if (umidade < 20) {
            return "Crítico";
        } else if (umidade <= 30) {
            return "Atenção";
        } else {
            return "Adequado";
        }
    }

    // RF02: Mapeamento de umidade do solo em matriz 4x4
    public static void cadastrarTalhoes() {
        System.out.println("\n--- MAPEAMENTO DE UMIDADE DO SOLO (4x4) ---");
        for (int i = 0; i < matrizUmidade.length; i++) {
            for (int j = 0; j < matrizUmidade[i].length; j++) {
                String codigo = obterCodigoTalhao(i, j);
                int umidade;
                do {
                    System.out.print("Informe a umidade (%) do talhão " + codigo + " [" + i + "][" + j + "]: ");
                    umidade = scanner.nextInt();
                    if (umidade < 0 || umidade > 100) {
                        System.out.println("Valor inválido. Informe um percentual entre 0 e 100.");
                    }
                } while (umidade < 0 || umidade > 100);

                matrizUmidade[i][j] = umidade;

                if (umidade < 30) {
                    System.out.println("ALERTA: O talhão " + codigo + " (" + umidade + "%) necessita de irrigação.");
                }
            }
        }
        scanner.nextLine(); // Consome quebra de linha pendente
        talhoesCadastrados = true;
        salvarMapaTalhoes();
    }

    // RF08 e RF09: Salvar os 16 talhões com status em CSV
    public static void salvarMapaTalhoes() {
        File arquivo = new File(ARQUIVO_TALHOES);
        try {
            if (!arquivo.exists()) {
                arquivo.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Erro ao criar arquivo do mapa: " + e.getMessage());
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(arquivo))) {
            writer.write("talhao,umidade,status");
            writer.newLine();

            for (int i = 0; i < matrizUmidade.length; i++) {
                for (int j = 0; j < matrizUmidade[i].length; j++) {
                    String codigo = obterCodigoTalhao(i, j);
                    int umidade = matrizUmidade[i][j];
                    String status = classificarTalhao(umidade);
                    writer.write(codigo + "," + umidade + "," + status);
                    writer.newLine();
                }
            }
            System.out.println("Mapa de umidade salvo em " + arquivo.getName());
        } catch (IOException e) {
            System.out.println("Erro ao salvar mapa de umidade: " + e.getMessage());
        }
    }

    // RF02: Exibir matriz 4x4 formatada na tela
    public static void exibirMapaCampo() {
        System.out.println("\n===== MAPA DO CAMPO (UMIDADE %) =====");
        if (!talhoesCadastrados && !carregarMapaDoArquivo()) {
            System.out.println("Nenhum dado de talhões cadastrado. Use a opção 1 primeiro.");
            return;
        }

        System.out.println("      Col 1   Col 2   Col 3   Col 4");
        for (int i = 0; i < matrizUmidade.length; i++) {
            char linhaLetra = (char) ('A' + i);
            System.out.print("[" + linhaLetra + "] ");
            for (int j = 0; j < matrizUmidade[i].length; j++) {
                System.out.printf("%6d%% ", matrizUmidade[i][j]);
            }
            System.out.println();
        }
    }

    // RF10: Relatório de irrigação (apenas Crítico e Atenção)
    public static void gerarRelatorioIrrigacao() {
        System.out.println("\n===== ALERTAS =====");
        if (!talhoesCadastrados && !carregarMapaDoArquivo()) {
            System.out.println("Nenhum dado de talhões cadastrado. Use a opção 1 primeiro.");
            return;
        }

        int totalAlertas = 0;
        for (int i = 0; i < matrizUmidade.length; i++) {
            for (int j = 0; j < matrizUmidade[i].length; j++) {
                int umidade = matrizUmidade[i][j];
                String status = classificarTalhao(umidade);
                if (status.equalsIgnoreCase("Crítico") || status.equalsIgnoreCase("Atenção")) {
                    String codigo = obterCodigoTalhao(i, j);
                    System.out.println(codigo + " - " + status + " (" + umidade + "%)");
                    totalAlertas++;
                }
            }
        }
        System.out.println("Total de alertas: " + totalAlertas);
    }

    // RF11: Montar indicadores do relatório gerencial da fazenda
    public static String montarTextoRelatorioGerencial(String dataRelatorio) {
        int somaUmidade = 0;
        int totalTalhoes = matrizUmidade.length * matrizUmidade[0].length;
        int adequados = 0;
        int criticos = 0;
        int necessitamIrrigacao = 0;

        int menorUmidade = matrizUmidade[0][0];
        int maiorUmidade = matrizUmidade[0][0];
        String talhaoMaisSeco = obterCodigoTalhao(0, 0) + " - " + menorUmidade + "%";
        String talhaoMaisUmido = obterCodigoTalhao(0, 0) + " - " + maiorUmidade + "%";

        for (int i = 0; i < matrizUmidade.length; i++) {
            for (int j = 0; j < matrizUmidade[i].length; j++) {
                int umidade = matrizUmidade[i][j];
                String codigo = obterCodigoTalhao(i, j);
                String status = classificarTalhao(umidade);

                somaUmidade += umidade;

                if (status.equalsIgnoreCase("Adequado")) {
                    adequados++;
                } else {
                    necessitamIrrigacao++;
                    if (status.equalsIgnoreCase("Crítico")) {
                        criticos++;
                    }
                }

                if (umidade < menorUmidade) {
                    menorUmidade = umidade;
                    talhaoMaisSeco = codigo + " - " + umidade + "%";
                }
                if (umidade > maiorUmidade) {
                    maiorUmidade = umidade;
                    talhaoMaisUmido = codigo + " - " + umidade + "%";
                }
            }
        }

        int mediaGeral = somaUmidade / totalTalhoes;
        int percentualIrrigacao = (necessitamIrrigacao * 100) / totalTalhoes;

        String texto = "===== RELATORIO DA FAZENDA =====\n";
        if (dataRelatorio.length() > 0) {
            texto += "Data: " + dataRelatorio + "\n";
        }
        texto += "Media Geral: " + mediaGeral + "%\n";
        texto += "Talhoes Criticos: " + criticos + "\n";
        texto += "Talhoes Adequados: " + adequados + "\n";
        texto += "Necessidade de Irrigacao: " + percentualIrrigacao + "%\n";
        texto += "Talhao mais seco: " + talhaoMaisSeco + "\n";
        texto += "Talhao mais umido: " + talhaoMaisUmido + "\n";

        return texto;
    }

    // RF11: Exibir relatório gerencial no console
    public static void gerarRelatorioGerencial() {
        System.out.println();
        if (!talhoesCadastrados && !carregarMapaDoArquivo()) {
            System.out.println("Nenhum dado de talhões cadastrado. Use a opção 1 primeiro.");
            return;
        }
        System.out.print(montarTextoRelatorioGerencial(""));
    }

    // RF12: Exportar relatório gerencial para relatorio_fazenda.txt
    public static void exportarRelatorio() {
        if (!talhoesCadastrados && !carregarMapaDoArquivo()) {
            System.out.println("Nenhum dado de talhões cadastrado. Use a opção 1 primeiro.");
            return;
        }

        String dataRelatorio = ultimaDataCadastrada;
        if (dataRelatorio.length() == 0) {
            System.out.print("Informe a data do relatório (dd/MM/yyyy): ");
            dataRelatorio = scanner.nextLine().trim();
        }

        File arquivo = new File(ARQUIVO_RELATORIO);
        try {
            if (!arquivo.exists()) {
                arquivo.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Erro ao criar arquivo de relatório: " + e.getMessage());
            return;
        }

        String conteudo = montarTextoRelatorioGerencial(dataRelatorio);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(arquivo))) {
            writer.write(conteudo);
            System.out.println("Relatório exportado com sucesso para " + arquivo.getName());
        } catch (IOException e) {
            System.out.println("Erro ao exportar relatório: " + e.getMessage());
        }
    }

    // Carrega mapa salvo em CSV caso o programa seja reiniciado
    public static boolean carregarMapaDoArquivo() {
        File arquivo = new File(ARQUIVO_TALHOES);
        if (!arquivo.exists()) {
            return false;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            reader.readLine(); // Ignora o cabeçalho
            String linha;
            int count = 0;

            while ((linha = reader.readLine()) != null && count < 16) {
                if (linha.trim().length() == 0) {
                    continue;
                }
                String[] partes = linha.split(",");
                if (partes.length >= 2) {
                    int i = count / 4;
                    int j = count % 4;
                    matrizUmidade[i][j] = Integer.parseInt(partes[1].trim());
                    count++;
                }
            }

            if (count == 16) {
                talhoesCadastrados = true;
                return true;
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }
}
