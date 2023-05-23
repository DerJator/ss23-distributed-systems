JC = javac
CPNOLIB = $(DIR_OUT)
CLASSPATH = $(DIR_OUT):$(shell printf %s: $(DIR_LIB)/**/*.jar).
JCFLAGS = -d $(DIR_OUT) -sourcepath $(DIR_SRC) -classpath $(CLASSPATH)

DIR_SRC := ./src
DIR_OUT := ./out
DIR_LIB := ./lib

SRC_FILES := $(shell find $(DIR_SRC) -name "*.java")
CLASS_FILES := $(patsubst %.java, $(DIR_OUT)/%.class, $(SRC_FILES:$(DIR_SRC)/%=%))

########################################

.PHONY: all

all: $(CLASS_FILES)
run-rmi-client: $(DIR_OUT)/vsue/rmi/VSAuctionRMIClient.class
	java -classpath $(CPNOLIB) vsue.rmi.VSAuctionRMIClient $(ARGS)
run-rmi-server: $(DIR_OUT)/vsue/rmi/VSAuctionRMIServer.class
	java -classpath $(CPNOLIB) vsue.rmi.VSAuctionRMIServer
run-vs-client: $(DIR_OUT)/vsue/rmi/VSClient.class
	java -classpath $(CPNOLIB) vsue.rmi.VSClient $(ARGS)
run-vs-server: $(DIR_OUT)/vsue/rmi/VSServer.class
	java -classpath $(CPNOLIB) vsue.rmi.VSServer
run-auction-client: $(DIR_OUT)/vsue/rmi/VSAuctionClient.class
	java -classpath $(CPNOLIB) vsue.rmi.VSAuctionClient $(ARGS)
run-auction-server: $(DIR_OUT)/vsue/rmi/VSAuctionServer.class
	java -classpath $(CPNOLIB) vsue.rmi.VSAuctionServer

$(DIR_OUT)/%.class: $(DIR_SRC)/%.java
	$(JC) $(JCFLAGS) $<



.PHONY: clean info
clean:
	-rm -r $(DIR_OUT)
info:
	$(info CLASSPATH:)
	$(info $(CLASSPATH))
	$(info SRC_FILES:)
	$(info $(SRC_FILES))
	$(info CLASS_FILES:)
	$(info $(CLASS_FILES))
