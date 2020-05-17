cd "../src/"
find . -name *.java | xargs javac
echo "compilation effectuée"
sleep 5

export HIDOOPSRC="/home/slahyan/Annee_2/Systems_concurrents/Projet/Hidoop/src"
export FILENAME="data.txt"

echo "lancement du NameNode" 
ssh diabolo "cd $HIDOOPSRC ; java hdfs.NameNode " &
sleep 2
echo "lancement des DataNodes et des Daemons"
ssh boole "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh boole "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9845" &
sleep 2
ssh yoda "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh yoda "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh kiss "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh kiss "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh queen "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh queen "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh solo "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh solo "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh wyvern "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh wyvern "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh gobelin "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh gobelin "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
ssh basilic "cd $HIDOOPSRC ; nohup java hdfs.DataNode & " &
sleep 2
ssh basilic "cd $HIDOOPSRC ; java ordo.DaemonImplemente 9847" &
sleep 2
cd $HIDOOPSRC
java application.MyMapReduce $FILENAME
