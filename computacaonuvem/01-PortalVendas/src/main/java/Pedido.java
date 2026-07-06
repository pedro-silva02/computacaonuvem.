public class Pedido {
	private int codigo;
	private String produto;
	private int quantidade;
	private double valor;
	private String status;

	public int getCodigo() {
		return codigo;
	}

	public void setCodigo(int codigo) {
		this.codigo = codigo;
	}

	public String getProduto() {
		return produto;
	}

	public void setProduto(String produto) {
		this.produto = produto;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(int quantidade) {
		this.quantidade = quantidade;
	}

	public double getValor() {
		return valor;
	}

	public void setValor(double valor) {
		this.valor = valor;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Pedido(int codigo, String produto, int quantidade, double valor, String status) {
		this.codigo = codigo;
		this.produto = produto;
		this.quantidade = quantidade;
		this.valor = valor;
		this.status = status;
	}

}