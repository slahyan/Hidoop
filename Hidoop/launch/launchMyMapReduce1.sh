cd "../src/"
find . -name *.java | xargs javac
echo "compilation effectuée"
sleep 5

export HIDOOPSRC="~/Annee2/Semestre2/ProjetDonnees/Hidoop_vf/src"
export FILENAME="filesample.txt"

echo "lancement du NameNode" 
ssh demusset -l "bspilkag" "cd $HIDOOPSRC ; java hdfs.NameNode " &
sleep 10
echo "lancement des DataNodes et des Daemons"
ssh troll -l "bspilkag" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 10
ssh troll -l "bspilkag" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9845" &
sleep 10
ssh yoda -l "bspilkag" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 10
ssh yoda -l "bspilkag" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 10
ssh leia -l "bspilkag" "cd $HIDOOPSRC; java application.MyMapReduce $FILENAME"
