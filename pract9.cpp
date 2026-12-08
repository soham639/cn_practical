#include<iostream>
#include<vector>
#include<algorithm>
using namespace std;

const int INF=16;

int main(){
    int n,m;

    cout<<"Enter no of routers and links";
    cin>>n>>m;

    vector<vector<int>> graph(n);

    cout<<"Enter links (router1  router2):\n";

    for(int i=0;i<m;i++){
        int u,v;
        cin>>u>>v;

        graph[u].push_back(v);
        graph[v].push_back(u);

    }
    vector<vector<int>> dist(n,vector<int>(n,INF));
    vector<vector<int>> nextHop(n,vector<int>(n,-1));

    //initially, every router knows itself
    for(int i=0;i<n;i++){
        dist[i][i]=0;

    }

    //direct neighbours are one hop away
    for(int i=0;i<n;i++){
        for(int v:graph[i]){
            dist[i][v]=1;
            nextHop[i][v]=v;
        }

    }

    //RIP distance-vector updates 
    bool changed = true;

    while(changed){
        changed = false;

        vector<vector<int>> newDist = dist;
        vector<vector<int>> newNextHop= nextHop;

        for(int i=0;i<n;i++){
            for(int destination=0;destination<n;destination++){
                    for (int neighbour:graph[i]){
                        if(dist[neighbour][destination]==INF)
                            continue;
                        
                        int newCost = 1 + dist[neighbour][destination];

                        if(newCost < newDist[i][destination] && newCost<INF){
                            newDist[i][destination] = newCost;
                            nextHop[i][destination] = neighbour;

                            changed =true;
                        }
                    }
            }
        }
        dist = newDist;
        nextHop = newNextHop;
    }

    int source;

    cout<<"\nEnter source router: ";
    cin>>source;

    cout<<"\nRIP Routing table for Router "<< source <<"\n";
    cout<<"Destination\tNext Hop\tHop Count\n";

    for(int destination = 0; destination<n;destination++){
        cout<<destination<<"\t\t";

        if(dist[source][destination]==INF){
            cout<<"-\t\tUnreachable\n";
            continue;

        }
        if(source==destination)
            cout<<"-\t\t";
        else
            cout<<nextHop[source][destination]<<"\t\t";
        
        cout<< dist[source][destination]<< "\n";
    }
    return 0;

}