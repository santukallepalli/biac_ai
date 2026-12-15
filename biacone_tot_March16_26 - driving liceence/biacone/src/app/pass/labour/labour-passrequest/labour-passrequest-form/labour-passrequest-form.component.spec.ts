import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { LabourPassrequestFormComponent } from './labour-passrequest-form.component';

describe('LabourPassrequestFormComponent', () => {
  let component: LabourPassrequestFormComponent;
  let fixture: ComponentFixture<LabourPassrequestFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ LabourPassrequestFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LabourPassrequestFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
