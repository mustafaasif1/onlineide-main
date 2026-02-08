import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom'; // Import useNavigate
import { Button } from '@/components/ui/button';
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import { Input } from '@/components/ui/input';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table';
import { Label } from '@/components/ui/label';
import { DialogClose } from '@radix-ui/react-dialog';
import { LogOut } from 'lucide-react';

const ManageProjects = () => {
  const [project, setProject] = useState("");
  const [projects, setProjects] = useState<
    { id: string; name: string; sourceFiles: any[]; users: string[] }[]
  >([]);
  const [newProjectName, setNewProjectName] = useState("");
  // const [projects, setProjects] = useState<
  //   {
  //     id: string;
  //     name: string;
  //     sourceFiles: { fileName: string; code: string }[];
  //     users: string[];
  //   }[]
  // >([]); // Change the type of projects to any[]

  const navigate = useNavigate();

  const API_GATEWAY_URL = "http://localhost:8082";

  const getProjects = async () => {
    try {
      const response = await fetch(`${API_GATEWAY_URL}/api/projects`);
      const data = await response.json();
      setProjects(data);
    } catch (error) {
      console.error("Error fetching projects:", error);
    }
  };

  const handleCreateProject = async () => {
    if (project.trim() === "") {
      return;
    }

    const newProject = project;
    const requestOptions = {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ projectName: newProject }),
    };

    try {
      const response = await fetch(
        `${API_GATEWAY_URL}/api/projects?projectName=${encodeURIComponent(
          newProject
        )}`,
        requestOptions
      );
      if (!response.ok) {
        throw new Error("Failed to create project");
      }
      const resProject = await response.json();
      setProjects((prev) => [...prev, resProject]);
      setProject("");
    } catch (error) {
      console.error("Error creating project:", error);
    }
  };

  const handleDeleteProject = async (name: string) => {
    try {
      const response = await fetch(
        `${API_GATEWAY_URL}/api/projects?projectName=${encodeURIComponent(
          name
        )}`,
        {
          method: "DELETE",
        }
      );

      if (!response.ok) {
        throw new Error("Failed to delete project");
      }

      const updatedProjects = projects.filter(
        (project) => project.name !== name
      );
      setProjects(updatedProjects);
    } catch (error) {
      console.error("Error deleting project:", error);
    }
  };

  const handleViewProject = (
    projectName: string,
    sourceFiles: { fileName: string; code: string }[]
  ) => {
    console.log("Projects:", projects);
    console.log("Project Name:", projectName);
    // const encodedSourceFiles = encodeURIComponent(JSON.stringify(sourceFiles));
    const jsonSourceFiles = JSON.stringify(sourceFiles);
    console.log("Json Source Files: ", jsonSourceFiles);
    navigate(
      // `/codeeditor/${projectName}/${encodedSourceFiles}`
      `/codeeditor/${projectName}`, { state: { jsonSourceFiles } }
    ); 
  };

  const handleLogout = () => {
    window.location.href = `${API_GATEWAY_URL}/logout`;
  };

  const handleRenameProject = async (project: any) => {
    if (newProjectName.trim() === "") {
      return;
    }

    const requestOptions = {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
    };

    try {
      const response = await fetch(
        `${API_GATEWAY_URL}/api/projects?projectName=${encodeURIComponent(
          project.name
        )}&newProjectName=${encodeURIComponent(newProjectName)}`,
        requestOptions
      );
      if (!response.ok) {
        throw new Error("Failed to rename project");
      }
      // const resProject = await response.json();
      // setProjects((prev) => [...prev, resProject]);
      getProjects();
      setNewProjectName("");
    } catch (error) {
      console.error("Error renaming project:", error);
    }
  };

  useEffect(() => {
    getProjects();
  }, []);

  return (
    <div className="flex flex-col h-screen container mx-auto mt-6">
      <div className="flex justify-between items-center mb-4">
        <h1 className="text-3xl font-bold">Manage Projects</h1>
        <Button onClick={handleLogout} className="flex items-center">
          <LogOut width={16} height={16} className="mr-2" />
          Logout
        </Button>
      </div>
      <div className="mb-3">
        <Dialog>
          <DialogTrigger asChild>
            <Button>New Project</Button>
          </DialogTrigger>
          <DialogContent>
            <DialogHeader>
              <DialogTitle>Create New Project</DialogTitle>
            </DialogHeader>
            <Label htmlFor="name">Project Name</Label>
            <Input
              id="name"
              placeholder="Project Name"
              value={project}
              onChange={(e) => setProject(e.target.value)}
            />
            <DialogFooter>
              <DialogClose asChild>
                <Button variant="outline" onClick={() => setProject("")}>
                  Cancel
                </Button>
              </DialogClose>
              <DialogClose asChild>
                <Button onClick={handleCreateProject}>Create</Button>
              </DialogClose>
            </DialogFooter>
          </DialogContent>
        </Dialog>
      </div>
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead>ID</TableHead>
            <TableHead>Name</TableHead>
            <TableHead>Source Files</TableHead>
            <TableHead>Users</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {projects.map((project) => (
            <TableRow key={project.id}>
              <TableCell>{project.id}</TableCell>
              <TableCell>{project.name}</TableCell>
              <TableCell>{project.sourceFiles?.length}</TableCell>
              <TableCell>{project.users?.length}</TableCell>
              <TableCell className="space-x-3">
                <Button
                  onClick={() =>
                    project &&
                    handleViewProject(project.name, project.sourceFiles)
                  }
                >
                  View
                </Button>
                <Button
                  variant="outline"
                  onClick={() => handleDeleteProject(project.name)}
                >
                  Delete
                </Button>
                <Dialog>
                  <DialogTrigger asChild>
                    <Button>Rename Project</Button>
                  </DialogTrigger>
                  <DialogContent className="p-4">
                    <DialogHeader>
                      <DialogTitle>Rename Project</DialogTitle>
                    </DialogHeader>
                    <div className="space-y-4">
                      <Label htmlFor="fileName" className="block">
                        The project name must be unique.
                      </Label>
                      <Input
                        id="fileName"
                        placeholder={project.name}
                        value={newProjectName}
                        onChange={(e) => setNewProjectName(e.target.value)}
                        className="w-full"
                      />
                    </div>
                    <DialogFooter className="mt-4 flex justify-end">
                      <DialogClose asChild>
                        <Button variant="outline">Cancel</Button>
                      </DialogClose>
                      <DialogClose asChild>
                        <Button onClick={() => handleRenameProject(project)}>Rename</Button>
                      </DialogClose>
                    </DialogFooter>
                  </DialogContent>
                </Dialog>
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
};

export default ManageProjects;
