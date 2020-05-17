echo "nettoyage des machines..." 
ssh demusset "pkill java" &
sleep 2
ssh boole "pkill java ; rm -r /tmp/Hidoop" &
sleep 2
ssh kiss "pkill java ; rm -r /tmp/Hidoop" &
sleep 2
ssh queen "pkill java ; rm -r /tmp/Hidoop" &
sleep 2
ssh yoda "pkill java ; rm -r /tmp/Hidoop" &
sleep 2
ssh solo "pkill java ; rm -r /tmp/Hidoop" &
sleep 2
ssh wyvern "pkill java ; rm -r /tmp/Hidoop" &
sleep 2
ssh gobelin "pkill java ; rm -r /tmp/Hidoop" &
sleep 2
ssh basilic "pkill java ; rm -r /tmp/Hidoop" &
sleep 2
ssh leia "cd ../../tmp ; rm -r Hidoop"
echo "nettoyage terminé !"

