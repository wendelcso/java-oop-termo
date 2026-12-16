.PHONY: all bclasses bjar run clean

all: bjar

bclasses:
	@mkdir -p build
	@javac -encoding UTF-8 -d build src/termo/Main.java src/termo/core/JogoTermo.java src/termo/model/Usuario.java src/termo/model/Estatisticas.java src/termo/persistence/BancoDePalavras.java src/termo/persistence/GerenciadorUsuarios.java src/termo/ui/PainelTentativa.java src/termo/ui/TecladoVirtual.java src/termo/ui/TelaCadastro.java src/termo/ui/TelaLogin.java src/termo/ui/TelaPrincipal.java

bjar: bclasses
	@mkdir -p bin
	@jar cfm bin/termo.jar MANIFEST.MF -C build .

run:
	@if [ -f ./bin/termo.jar ]; then java -jar ./bin/termo.jar; else echo "Error: ./bin/termo.jar not found. Run 'make' first."; exit 1; fi

clean:
	@rm -rf ./build ./bin/*
