import { useState } from 'react';
import { Share2Icon } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Popover, PopoverContent, PopoverTrigger } from '@/components/ui/popover';
import { useToast } from '../ui/use-toast';

export function ShareButton({ projectName }: { projectName: any }) {
  const[gitlabUser, setGitlabUser] = useState("");
  // const [shareStatus, setShareStatus] = useState("");
  const { toast } = useToast();

  const handleGitlabUserChange = (event: any) => {
    setGitlabUser(event.target.value);
  };

  const API_GATEWAY_URL = "http://localhost:8082";

  const handleSubmit = () => {
    // Check if gitlab user name is not empty -> not sure if this is necessary
    // if (gitlabUser.trim() !== '') {

    const url = `${API_GATEWAY_URL}/api/projects/addUser?projectName=${encodeURIComponent(
      projectName ?? ""
    )}&gitlabUser=${encodeURIComponent(gitlabUser ?? "")}`;

    fetch(url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
    }).catch((error) => console.error("Error:", error));

    // Show toast
    toast({
      title: "Project Shared",
      description: `The project has been shared with ${gitlabUser} successfully.`,
    });

    // Close popover
    // }
  };

  return (
    <Popover>
      <PopoverTrigger asChild>
        <Button variant="secondary">Share</Button>
      </PopoverTrigger>
      <PopoverContent align="start" className="w-[520px]">
        <div className="flex flex-col space-y-2 text-center sm:text-left">
          <h3 className="text-lg font-semibold">Share Project</h3>
          <p className="text-sm text-muted-foreground">
            The project you want to share is Project {projectName}. Enter the
            Gitlab username of the person you want to share this project with.
          </p>
        </div>
        <div className="flex items-center space-x-2 pt-4">
          <div className="grid flex-1 gap-2">
            <Label htmlFor="email" className="sr-only">
              Gitlab Username
            </Label>
            <Input
              id="gitlabUser"
              type="text"
              value={gitlabUser}
              onChange={handleGitlabUserChange}
              placeholder="Gitlab username"
              className="h-9"
            />
          </div>
          <Button onClick={handleSubmit} size="sm" className="px-3">
            <span className="sr-only">Share</span>
            <Share2Icon className="h-4 w-4" />
          </Button>
          {/* <p className="text-sm text-muted-foreground">{shareStatus}</p> */}
        </div>
      </PopoverContent>
    </Popover>
  );
}
