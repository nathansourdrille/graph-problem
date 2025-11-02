SRC_DIR = ./src
BIN_DIR = ./classes

SRC = $(wildcard $(SRC_DIR)/graphro/*.java)
CLASSES = $(patsubst $(SRC_DIR)/%.java,$(BIN_DIR)/%.class,$(SRC))

compil: $(CLASSES)

$(BIN_DIR)/%.class: $(SRC_DIR)/%.java
	javac -d $(BIN_DIR) -sourcepath $(SRC_DIR) -classpath $(BIN_DIR) $<

run: compil
	java -classpath $(BIN_DIR) graphro.GraphROEleve

clean:
	rm -rf $(BIN_DIR)/*

