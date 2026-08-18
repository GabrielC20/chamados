package facemp.edu.br.chamados;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GeradorPdfRelatorio {

    private Context context;
    private SimpleDateFormat dateFormat;
    private SimpleDateFormat dateTimeFormat;

    // Dimensões da página A4 em pontos
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN_LEFT = 25;
    private static final int MARGIN_RIGHT = 25;
    private static final int MARGIN_TOP = 45;
    private static final int MARGIN_BOTTOM = 45;

    // Cores modernas e profissionais
    private static final int COLOR_HEADER = Color.parseColor("#1A237E"); // Azul escuro
    private static final int COLOR_HEADER_TEXT = Color.WHITE;
    private static final int COLOR_WHITE = Color.WHITE;
    private static final int COLOR_TEXT_PRIMARY = Color.parseColor("#37474F");
    private static final int COLOR_TEXT_SECONDARY = Color.parseColor("#78909C");
    private static final int COLOR_ROW_EVEN = Color.WHITE;
    private static final int COLOR_ROW_ODD = Color.parseColor("#ECEFF1");
    private static final int COLOR_BORDER = Color.parseColor("#CFD8DC");
    private static final int COLOR_SUCCESS = Color.parseColor("#2E7D32");
    private static final int COLOR_WARNING = Color.parseColor("#EF6C00");
    private static final int COLOR_FOOTER = Color.parseColor("#263238");

    public GeradorPdfRelatorio(Context context) {
        this.context = context;
        this.dateFormat = new SimpleDateFormat("dd 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));
        this.dateTimeFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("pt", "BR"));
    }

    public boolean gerarRelatorio(List<Chamado> chamados, Date dataInicio, Date dataFim) {
        if (chamados == null || chamados.isEmpty()) {
            Toast.makeText(context, R.string.nenhum_chamado_periodo, Toast.LENGTH_LONG).show();
            return false;
        }

        PdfDocument document = new PdfDocument();
        
        int totalPaginas = calcularTotalPaginas(chamados);
        
        for (int pageNum = 1; pageNum <= totalPaginas; pageNum++) {
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint paint = new Paint();
            paint.setAntiAlias(true);

            // Desenhar fundo da página
            desenharFundoPagina(canvas, paint);
            
            // Cabeçalho
            desenharCabecalho(canvas, paint, dataInicio, dataFim, chamados.size(), pageNum, totalPaginas);

            // Tabela
            int tableStartY = 95;
            int tableEndY = PAGE_HEIGHT - 50;
            
            List<Chamado> pageChamados;
            if (pageNum == 1) {
                pageChamados = chamados;
            } else {
                int startIndex = (pageNum - 1) * 10;
                pageChamados = chamados.subList(startIndex, Math.min(startIndex + 10, chamados.size()));
            }
            
            desenharTabelaMelhorada(canvas, paint, pageChamados, tableStartY, tableEndY, pageNum, totalPaginas);

            // Rodapé
            desenharRodape(canvas, paint, pageNum, totalPaginas);

            document.finishPage(page);
        }

        return salvarPdf(document, dataInicio, dataFim);
    }

    private int calcularTotalPaginas(List<Chamado> chamados) {
        int linhasPorPagina = 10;
        return (int) Math.ceil((double) chamados.size() / linhasPorPagina);
    }

    private void desenharFundoPagina(Canvas canvas, Paint paint) {
        paint.setColor(Color.parseColor("#FAFAFA"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(0, 0, PAGE_WIDTH, PAGE_HEIGHT, paint);
    }

    private void desenharCabecalho(Canvas canvas, Paint paint, Date dataInicio, Date dataFim, 
            int totalChamados, int paginaAtual, int totalPaginas) {
        
        // Barra colorida no topo
        paint.setColor(COLOR_HEADER);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(0, 0, PAGE_WIDTH, 70, paint);

        // Título
        paint.setColor(COLOR_HEADER_TEXT);
        paint.setTextSize(20);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        String titulo = context.getString(R.string.titulo_relatorio_pdf);
        canvas.drawText(titulo, MARGIN_LEFT, 28, paint);

        // Informações do período
        paint.setTextSize(9);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        
        String periodo = context.getString(R.string.periodo) + ": " + 
                dateFormat.format(dataInicio) + " até " + dateFormat.format(dataFim);
        canvas.drawText(periodo, MARGIN_LEFT, 45, paint);

        // Total
        String total = context.getString(R.string.total_chamados) + ": " + totalChamados;
        canvas.drawText(total, MARGIN_LEFT, 58, paint);

        // Página atual
        paint.setTextAlign(Paint.Align.RIGHT);
        String infoPagina = "Página " + paginaAtual + " / " + totalPaginas;
        canvas.drawText(infoPagina, PAGE_WIDTH - MARGIN_RIGHT, 28, paint);

        // Data de geração
        String dataGeracao = context.getString(R.string.data_geracao) + ": " + 
                dateTimeFormat.format(new Date());
        paint.setTextSize(8);
        canvas.drawText(dataGeracao, PAGE_WIDTH - MARGIN_RIGHT, 45, paint);
        
        paint.setTextAlign(Paint.Align.LEFT);
    }

    private void desenharTabelaMelhorada(Canvas canvas, Paint paint, List<Chamado> chamados,
            int startY, int endY, int paginaAtual, int totalPaginas) {
        
        // Larguras das colunas - Otimizadas para melhor visualização
        int[] colWidths = {180, 100, 75, 75, 55}; // Desc, Empresa, Início, Fim, Status
        int tableWidth = 0;
        for (int w : colWidths) tableWidth += w;
        
        int tableStartX = (PAGE_WIDTH - tableWidth) / 2;
        
        // Cabeçalho da tabela
        int headerHeight = 28;
        
        // Fundo do cabeçalho
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(COLOR_HEADER);
        canvas.drawRect(tableStartX, startY, tableStartX + tableWidth, startY + headerHeight, paint);
        
        // Texto do cabeçalho
        paint.setColor(COLOR_HEADER_TEXT);
        paint.setTextSize(9);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        
        String[] headers = {
                context.getString(R.string.descricao),
                context.getString(R.string.empresa),
                context.getString(R.string.data_inicio),
                context.getString(R.string.data_fim),
                context.getString(R.string.status)
        };
        
        int[] colPositions = new int[headers.length];
        colPositions[0] = tableStartX;
        for (int i = 1; i < headers.length; i++) {
            colPositions[i] = colPositions[i-1] + colWidths[i-1];
        }
        
        int textY = startY + 18;
        for (int i = 0; i < headers.length; i++) {
            canvas.drawText(headers[i].toUpperCase(), colPositions[i] + 8, textY, paint);
        }
        
        // Linhas de dados
        int rowHeight = 55;
        int currentY = startY + headerHeight;
        
        for (int i = 0; i < chamados.size(); i++) {
            if (currentY + rowHeight > endY) break;
            
            Chamado chamado = chamados.get(i);
            
            // Cor de fundo da linha
            paint.setStyle(Paint.Style.FILL);
            if (i % 2 == 0) {
                paint.setColor(COLOR_ROW_EVEN);
            } else {
                paint.setColor(COLOR_ROW_ODD);
            }
            canvas.drawRect(tableStartX, currentY, tableStartX + tableWidth, currentY + rowHeight, paint);
            
            // Bordas das células (vertical)
            paint.setColor(COLOR_BORDER);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(0.5f);
            
            // Linha horizontal superior
            canvas.drawLine(tableStartX, currentY, tableStartX + tableWidth, currentY, paint);
            
            // Linhas verticais
            for (int col = 0; col <= headers.length; col++) {
                int x = tableStartX + (col > 0 ? colWidths[col-1] : 0);
                if (col == 0) x = tableStartX;
                else if (col < headers.length) x = colPositions[col];
                else x = tableStartX + tableWidth;
                
                canvas.drawLine(x, currentY, x, currentY + rowHeight, paint);
            }
            
            // Conteúdo das células
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(COLOR_TEXT_PRIMARY);
            paint.setTextSize(8);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            
            // Descrição - com quebra de linha
            String descricao = chamado.getDescricao() != null ? chamado.getDescricao() : "-";
            List<String> descLines = wrapText(descricao, colWidths[0] - 15, paint);
            int lineY = currentY + 18;
            for (int j = 0; j < Math.min(descLines.size(), 2); j++) {
                canvas.drawText(descLines.get(j), colPositions[0] + 8, lineY + (j * 12), paint);
            }
            
            // Empresa - com quebra de linha igual à descrição
            String empresa = chamado.getEmpresaNome() != null ? chamado.getEmpresaNome() : "-";
            List<String> empresaLines = wrapText(empresa, colWidths[1] - 15, paint);
            int empresaLineY = currentY + 18;
            for (int j = 0; j < Math.min(empresaLines.size(), 2); j++) {
                canvas.drawText(empresaLines.get(j), colPositions[1] + 8, empresaLineY + (j * 12), paint);
            }
            
            // Data início
            String dataInicio = chamado.getHoraInicio() != null ? 
                    dateTimeFormat.format(chamado.getHoraInicio()) : "-";
            canvas.drawText(dataInicio, colPositions[2] + 5, currentY + 32, paint);
            
            // Data fim
            String dataFim = chamado.getHoraFim() != null ? 
                    dateTimeFormat.format(chamado.getHoraFim()) : "-";
            canvas.drawText(dataFim, colPositions[3] + 5, currentY + 32, paint);
            
            // Status com cor
            String status = chamado.isConcluido() ? 
                    context.getString(R.string.concluido) : 
                    context.getString(R.string.em_aberto);
            
            if (chamado.isConcluido()) {
                paint.setColor(COLOR_SUCCESS);
            } else {
                paint.setColor(COLOR_WARNING);
            }
            paint.setTextSize(7);
            canvas.drawText(status.toUpperCase(), colPositions[4] + 5, currentY + 32, paint);
            
            currentY += rowHeight;
        }
        
        // Linha final da tabela
        paint.setColor(COLOR_HEADER);
        paint.setStrokeWidth(1.5f);
        canvas.drawLine(tableStartX, currentY, tableStartX + tableWidth, currentY, paint);
        
        // Linha vertical final
        paint.setColor(COLOR_BORDER);
        paint.setStrokeWidth(0.5f);
        canvas.drawLine(tableStartX + tableWidth, startY, tableStartX + tableWidth, currentY, paint);
    }

    private List<String> wrapText(String text, int maxWidth, Paint paint) {
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        if (text == null || text.isEmpty()) {
            lines.add("-");
            return lines;
        }

        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            String testLine = currentLine.length() == 0 ? word : currentLine.toString() + " " + word;
            float textWidth = paint.measureText(testLine);

            if (textWidth > maxWidth && currentLine.length() > 0) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder(word);
            } else {
                currentLine = new StringBuilder(testLine);
            }
        }

        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }

        return lines;
    }

    private void desenharRodape(Canvas canvas, Paint paint, int numeroPagina, int totalPaginas) {
        int y = PAGE_HEIGHT - 25;

        // Fundo do rodapé
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(COLOR_FOOTER);
        canvas.drawRect(0, y - 5, PAGE_WIDTH, PAGE_HEIGHT, paint);

        // Texto do rodapé
        paint.setColor(Color.parseColor("#B0BEC5"));
        paint.setTextSize(8);
        paint.setTextAlign(Paint.Align.CENTER);
        
        String appName = context.getString(R.string.app_name);
        String rodape = appName + " | " + context.getString(R.string.titulo_relatorio_pdf) + 
                        " | Página " + numeroPagina + " de " + totalPaginas;
        canvas.drawText(rodape, PAGE_WIDTH / 2, y + 12, paint);
        
        paint.setTextAlign(Paint.Align.LEFT);
    }

    private boolean salvarPdf(PdfDocument document, Date dataInicio, Date dataFim) {
        File pdfDir;
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            pdfDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        } else {
            pdfDir = new File(Environment.getExternalStorageDirectory(), "Download");
        }

        if (!pdfDir.exists()) {
            pdfDir.mkdirs();
        }

        String nomeArquivo = "Relatorio_Chamados_" + 
                new SimpleDateFormat("yyyyMMdd_HHmmss", new Locale("pt", "BR")).format(new Date()) + 
                ".pdf";
        File pdfFile = new File(pdfDir, nomeArquivo);

        try {
            FileOutputStream fos = new FileOutputStream(pdfFile);
            document.writeTo(fos);
            document.close();
            fos.close();

            compartilharPdf(pdfFile);
            return true;

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Erro ao salvar PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }

    private void compartilharPdf(File pdfFile) {
        Uri pdfUri;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            pdfUri = FileProvider.getUriForFile(context, 
                    context.getPackageName() + ".fileprovider", 
                    pdfFile);
        } else {
            pdfUri = Uri.fromFile(pdfFile);
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Relatório de Chamados");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Segue em anexo o relatório de chamados.");
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        Intent chooser = Intent.createChooser(shareIntent, "Compartilhar Relatório");
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(chooser);
    }
}
