cd "../src/"
find . -name *.java | xargs javac
echo "compilation effectuée"
sleep 5

export HIDOOPSRC="/home/slahyan/Annee_2/Systems_concurrents/Projet/Hidoop/src"
export FILENAME="data.txt"

echo "lancement du NameNode" 
ssh demusset -l "slahyan" "cd $HIDOOPSRC ; java hdfs.NameNode " &
sleep 2
echo "lancement des DataNodes et des Daemons"
ssh boole -l "slahyan" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh boole -l "slahyan" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9845" &
sleep 2
ssh yoda -l "slahyan" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh yoda -l "slahyan" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh kiss -l "slahyan" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh kiss -l "slahyan" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh queen -l "slahyan" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh queen -l "slahyan" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh solo -l "slahyan" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh solo -l "slahyan" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh wyvern -l "slahyan" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh wyvern -l "slahyan" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh gobelin -l "slahyan" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh gobelin -l "slahyan" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh basilic -l "slahyan" "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh basilic -l "slahyan" "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh leia -l "slahyan" "cd $HIDOOPSRC; java application.MyMapReduce $FILENAME"
